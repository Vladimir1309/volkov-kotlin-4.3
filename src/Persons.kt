abstract class Person(
    val id: Int = StateRegistry.generatePersonId(),
    val name: String
)

class NaturalPerson(
    id: Int = StateRegistry.generatePersonId(),
    name: String,
    val surname: String,
    val patronymic: String? = null,
    val passport: String = StateRegistry.generatePassport(),
    var birthDate: String? = null,
    var address: String? = null
) : Person(id, name), Payer, Payee {

    var budget: Double = 0.0
        set(value) {
            if (value >= 0.0) {
                field = value
            }
        }

    val fullName: String
        get() = if (patronymic != null) {
            "$surname $name $patronymic"
        } else {
            "$surname $name"
        }

    val shortName: String
        get() {
            val nameInitial = name.firstOrNull()?.let { "$it." } ?: ""
            val patronymicInitial = patronymic?.firstOrNull()?.let { " $it." } ?: ""
            return "$surname $nameInitial$patronymicInitial".trim()
        }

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
}

open class LegalPerson(
    id: Int = StateRegistry.generatePersonId(),
    name: String,
    val inn: String = StateRegistry.generateINN()
) : Person(id, name)

class User(
    val personId: Int,
    val login: String,
    private var password: String = "default123"
) {
    var email: String = ""
        set(value) {
            if (value.contains("@")) {
                field = value
            }
        }

    val isNatural: Boolean
        get() = StateRegistry.findPersonById(personId) is NaturalPerson

    val name: String
        get() = StateRegistry.findPersonById(personId)?.name ?: "Неизвестный субъект"

    val surname: String?
        get() = if (isNatural) {
            (StateRegistry.findPersonById(personId) as? NaturalPerson)?.surname
        } else {
            null
        }

    val patronymic: String?
        get() = if (isNatural) {
            (StateRegistry.findPersonById(personId) as? NaturalPerson)?.patronymic
        } else {
            null
        }

    val passport: String?
        get() = if (isNatural) {
            (StateRegistry.findPersonById(personId) as? NaturalPerson)?.passport
        } else {
            null
        }

    val fullName: String?
        get() = if (isNatural) {
            (StateRegistry.findPersonById(personId) as? NaturalPerson)?.fullName
        } else {
            null
        }

    val shortName: String
        get() = if (isNatural) {
            (StateRegistry.findPersonById(personId) as? NaturalPerson)?.shortName ?: name
        } else {
            "Николаев П."
        }
}
