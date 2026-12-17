interface Payer {
    fun withdraw(amount: Double)
}

interface Payee {
    fun deposit(amount: Double)
}

interface Movable {
    var mileage: Double
    val range: Double
}

interface CombustionMovable : Movable {
    val tankCapacity: Double
    var fuelLevel: Double
}

interface ElectricMovable : Movable {
    val batteryCapacity: Double
    var chargeLevel: Double
}

interface Bearing {
    val bodyType: BodyType
}

interface Rentable {
    val price: Double
    val hourlyRate: Double
        get() = price * Fleet.TariffConfig.HOURLY_RENT_COEFFICIENT
}

interface Leasable {
    val price: Double
    val dailyRate: Double
        get() = price * Fleet.TariffConfig.DAILY_LEASE_COEFFICIENT
}
