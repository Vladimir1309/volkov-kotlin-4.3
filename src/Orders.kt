import java.util.UUID

sealed class Order {
    val id: String = generateOrderId()
    val timestamp: Long = System.currentTimeMillis()
    abstract val payer: Payer
    abstract val stockItem: StockItem
    abstract val agents: List<Fleet.Employee>

    companion object {
        fun generateOrderId(): String {
            return UUID.randomUUID().toString().take(8).uppercase()
        }
    }

    protected fun formatReceipt(): String {
        val typeName = when (this) {
            is SaleOrder -> "SaleOrder"
            is RentalOrder -> "RentalOrder"
            is LeasingOrder -> "LeasingOrder"
        }

        val counterpartyName = (payer as? Person)?.name ?: "Неизвестно"
        val totalAmount = when (this) {
            is SaleOrder -> stockItem.price
            is RentalOrder -> (stockItem as? Rentable)?.let { it.hourlyRate * hours } ?: 0.0
            is LeasingOrder -> (stockItem as? Leasable)?.let { it.dailyRate * days } ?: 0.0
        }
        val agentsNames = agents.joinToString(", ") { it.user.shortName }

        return buildString {
            appendLine("=== ФИСКАЛЬНЫЙ ОТЧЕТ ЖУРНАЛА ТРАНЗАКЦИЙ ===")
            appendLine("[$typeName №$id] Дата: $timestamp | Контрагент: $counterpartyName | Авто: ${stockItem.brand} (${stockItem.color}) | Сумма: $totalAmount руб. | Оформил: $agentsNames | Статус актива: ${stockItem.status}")
            append("===========================================")
        }
    }

    data class SaleOrder(
        override val payer: Payer,
        val payee: Payee,
        override val stockItem: StockItem,
        override val agents: List<Fleet.Employee>
    ) : Order() {
        override fun toString(): String = formatReceipt()
    }

    data class RentalOrder(
        override val payer: Payer,
        override val stockItem: StockItem,
        override val agents: List<Fleet.Employee>,
        val hours: Int
    ) : Order() {
        init {
            if (payer !is NaturalPerson) {
                println("[Предупреждение] Прокат доступен только для физических лиц.")
            }
            if (stockItem !is Rentable) {
                println("[Предупреждение] Выбранное ТС недоступно для проката.")
            }
        }

        override fun toString(): String = formatReceipt()
    }

    data class LeasingOrder(
        override val payer: Payer,
        override val stockItem: StockItem,
        override val agents: List<Fleet.Employee>,
        val days: Int
    ) : Order() {
        init {
            if (payer is NaturalPerson) {
                println("[Предупреждение] Лизинг доступен только для юридических лиц.")
            }
            if (stockItem !is Leasable) {
                println("[Предупреждение] Выбранное ТС недоступно для лизинга.")
            }
        }

        override fun toString(): String = formatReceipt()
    }
}
