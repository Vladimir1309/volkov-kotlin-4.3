import java.time.LocalDate
import java.time.format.DateTimeFormatter

class Fleet(
    id: Int = StateRegistry.generatePersonId(),
    name: String,
    initialBudget: Double = 0.0
) : LegalPerson(id, name), Payer, Payee {

    object TariffConfig {
        const val HOURLY_RENT_COEFFICIENT = 0.001
        const val DAILY_LEASE_COEFFICIENT = 0.005
    }

    var budget: Double = initialBudget

    val staff = mutableListOf<Employee>()
    val clients = mutableListOf<User>()
    private val stock = mutableListOf<StockItem>()
    private val orders = mutableListOf<Order>()

    override fun withdraw(amount: Double) {
        if (amount > 0.0 && budget >= amount) {
            budget -= amount
        }
    }

    override fun deposit(amount: Double) {
        if (amount > 0.0) {
            budget += amount
        }
    }

    fun addStockCard(stockItem: StockItem) {
        stock.add(stockItem)
    }

    fun addVehicle(vehicleVin: String, price: Double) {
        val vehicle = StateRegistry.findVehicleByVin(vehicleVin) ?: return
        val bodyType = if (vehicle is Bearing) vehicle.bodyType else BodyType.None
        stock.add(createStockItem(vehicleVin, price, bodyType))
    }

    fun removeVehicle(vehicleVin: String) {
        stock.removeAll { it.vehicleVin == vehicleVin }
    }

    abstract inner class Employee(
        val user: User,
        protected var baseSalary: Double,
        protected var commissionRate: Double,
        val employmentDate: String = LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
    ) {
        var isOnDuty: Boolean = false
        var dealsCount: Int = 0

        abstract fun calculateMonthlyPay(): Double
    }

    inner class SalesManager(
        user: User,
        baseSalary: Double,
        commissionRate: Double,
        employmentDate: String = LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
    ) : Employee(user, baseSalary, commissionRate, employmentDate) {

        override fun calculateMonthlyPay(): Double {
            return baseSalary + (dealsCount * 50000.0 * commissionRate)
        }

        fun processDeal(payer: Payer, payee: Payee, stockItem: StockItem) {
            val isB2C = payer is Fleet || payee is Fleet

            if (isB2C) {
                payer.withdraw(stockItem.price)
                payee.deposit(stockItem.price)

                if (payee is Fleet) {
                    this@Fleet.removeVehicle(stockItem.vehicleVin)
                } else if (payer is Fleet) {
                    this@Fleet.addStockCard(stockItem)
                }
            } else {
                val fee = stockItem.price * commissionRate
                val remainder = stockItem.price - fee

                payer.withdraw(stockItem.price)
                payee.deposit(remainder)
                this@Fleet.deposit(fee)

                println("[C2C Маркетплейс] Удержана комиссия автосалона: $fee руб. Продавцу переведено: $remainder руб.")
            }

            if (payer is Person) {
                StateRegistry.setOwner(stockItem.vehicleVin, payer.id)
            }
        }

        fun processRent(payer: Payer, stockItem: StockItem, hours: Int) {
            val rentableItem = stockItem as? Rentable ?: return
            val cost = rentableItem.hourlyRate * hours

            payer.withdraw(cost)
            this@Fleet.deposit(cost)
            stockItem.status = OperationalStatus.RENTED
        }

        fun processLease(payer: Payer, stockItem: StockItem, days: Int) {
            val leasableItem = stockItem as? Leasable ?: return
            val cost = leasableItem.dailyRate * days

            payer.withdraw(cost)
            this@Fleet.deposit(cost)
            stockItem.status = OperationalStatus.LEASED
        }
    }

    inner class AppraisalManager(
        user: User,
        baseSalary: Double,
        commissionRate: Double,
        employmentDate: String = LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
    ) : Employee(user, baseSalary, commissionRate, employmentDate) {

        override fun calculateMonthlyPay(): Double {
            return baseSalary + (dealsCount * 30000.0 * commissionRate)
        }

        fun calculateAppraisalValue(vehicle: Vehicle): Double {
            return if (vehicle is Bearing) {
                val residualValue = vehicle.price * (1.0 - (vehicle.mileage / 500000.0))
                if (residualValue < 50000.0) 50000.0 else residualValue
            } else {
                vehicle.price * 0.5
            }
        }
    }

    fun makeDeal(order: Order) {
        val availableManager = staff
            .filterIsInstance<SalesManager>()
            .filter { it.isOnDuty }
            .minByOrNull { it.dealsCount }

        if (availableManager == null) {
            println("[Ошибка ERP] Сделка отменена: нет доступных менеджеров")
            return
        }

        val manager = order.agents.filterIsInstance<SalesManager>().firstOrNull() ?: availableManager

        when (order) {
            is Order.SaleOrder -> {
                if (order.payer is Fleet) {
                    val appraiser = order.agents.filterIsInstance<AppraisalManager>().firstOrNull()
                        ?: staff.filterIsInstance<AppraisalManager>().filter { it.isOnDuty }.minByOrNull { it.dealsCount }
                    val vehicle = StateRegistry.findVehicleByVin(order.stockItem.vehicleVin)
                    if (appraiser != null && vehicle != null) {
                        appraiser.calculateAppraisalValue(vehicle)
                    }
                }
                manager.processDeal(order.payer, order.payee, order.stockItem)
            }
            is Order.RentalOrder -> {
                manager.processRent(order.payer, order.stockItem, order.hours)
            }
            is Order.LeasingOrder -> {
                manager.processLease(order.payer, order.stockItem, order.days)
            }
        }

        for (agent in order.agents) {
            agent.dealsCount++
        }

        orders.add(order)
        println(order)
    }

    fun printFinancialReport() {
        var totalTurnover = 0.0
        var serviceRevenue = 0.0

        for (order in orders) {
            when (order) {
                is Order.SaleOrder -> {
                    totalTurnover += order.stockItem.price
                }
                is Order.RentalOrder -> {
                    val cost = (order.stockItem as? Rentable)?.let { it.hourlyRate * order.hours } ?: 0.0
                    totalTurnover += cost
                    serviceRevenue += cost
                }
                is Order.LeasingOrder -> {
                    val cost = (order.stockItem as? Leasable)?.let { it.dailyRate * order.days } ?: 0.0
                    totalTurnover += cost
                    serviceRevenue += cost
                }
            }
        }

        val metrics = Triple(orders.size, totalTurnover, serviceRevenue)
        val (count, turnover, revenue) = metrics
        val serviceShare = if (turnover > 0.0) (revenue / turnover) * 100.0 else 0.0

        println("\n=== СВОДНЫЙ АУДИТОРСКИЙ ОТЧЕТ ХОЛДИНГА ===")
        println("Всего коммерческих ордеров в журнале: $count")
        println("Совокупный финансовый оборот: $turnover руб.")
        println("Выручка от аренды и лизинга: $revenue руб.")
        println("Доля краткосрочных сервисов в обороте: $serviceShare%")
        println("==========================================")
    }
}
