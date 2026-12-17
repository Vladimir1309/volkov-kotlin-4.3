enum class Color(val hex: String) {
    RED("#FF0000"),
    BLACK("#000000"),
    WHITE("#FFFFFF"),
    SILVER("#C0C0C0")
}

enum class OperationalStatus {
    AVAILABLE,
    RENTED,
    LEASED,
    ACTIVE_DUTY
}

sealed interface BodyType {
    data object None : BodyType

    enum class PassengerCar : BodyType {
        SEDAN,
        SUV,
        HATCHBACK
    }

    enum class CommercialTruck : BodyType {
        DUMPER,
        VAN,
        FLATBED,
        TANKER
    }

    enum class PublicBus : BodyType {
        SINGLE_DECKER,
        DOUBLE_DECKER,
        ARTICULATED
    }
}

sealed interface Model {
    val name: String

    enum class Volvo : Model {
        S60,
        XC60,
        XC90
    }

    enum class Hyundai : Model {
        SOLARIS,
        CRETA,
        TUCSON
    }

    enum class Kamaz : Model {
        KAMAZ_5490,
        KAMAZ_65115
    }

    enum class Lada : Model {
        GRANTA,
        VESTA,
        NIVA_TRAVEL
    }
}
