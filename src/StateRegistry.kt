import java.util.UUID
import kotlin.random.Random

object StateRegistry {
    private val parties = mutableListOf<Person>()
    private val vehicles = mutableListOf<Vehicle>()

    fun generatePersonId(): Int = Random.nextInt(100000, 1000000)

    fun generatePassport(): String {
        return (1..10).map { Random.nextInt(0, 10) }.joinToString("")
    }

    fun generateINN(): String {
        return (1..12).map { Random.nextInt(0, 10) }.joinToString("")
    }

    fun generateVIN(): String {
        return UUID.randomUUID()
            .toString()
            .replace("-", "")
            .take(17)
            .uppercase()
    }

    fun registerSubject(person: Person) {
        parties.add(person)
    }

    fun registerVehicle(vehicle: Vehicle) {
        vehicles.add(vehicle)
    }

    fun setOwner(vin: String, newOwnerId: Int) {
        findVehicleByVin(vin)?.ownerId = newOwnerId
    }

    fun getOwnerId(vin: String): Int? {
        return findVehicleByVin(vin)?.ownerId
    }

    fun findPersonById(id: Int): Person? {
        return parties.find { it.id == id }
    }

    fun findVehicleByVin(vin: String): Vehicle? {
        return vehicles.find { it.vin == vin }
    }

    fun assembleVehicle(
        vin: String = generateVIN(),
        brandModel: Model,
        color: Color,
        bodyType: BodyType,
        tankCapacity: Double = 0.0,
        batteryCapacity: Double = 0.0
    ): Vehicle {
        val vehicle: Vehicle = when (bodyType) {
            is BodyType.PassengerCar -> when {
                tankCapacity > 0.0 && batteryCapacity > 0.0 -> object : Car(vin, brandModel, color, bodyType), CombustionMovable, ElectricMovable {
                    override val tankCapacity: Double = tankCapacity
                    override var fuelLevel: Double = tankCapacity
                    override val batteryCapacity: Double = batteryCapacity
                    override var chargeLevel: Double = batteryCapacity
                    override val range: Double
                        get() = (fuelLevel * 12.5) + (chargeLevel * 5.0)
                }
                tankCapacity > 0.0 -> object : Car(vin, brandModel, color, bodyType), CombustionMovable {
                    override val tankCapacity: Double = tankCapacity
                    override var fuelLevel: Double = tankCapacity
                    override val range: Double
                        get() = fuelLevel * 12.5
                }
                batteryCapacity > 0.0 -> object : Car(vin, brandModel, color, bodyType), ElectricMovable {
                    override val batteryCapacity: Double = batteryCapacity
                    override var chargeLevel: Double = batteryCapacity
                    override val range: Double
                        get() = chargeLevel * 5.0
                }
                else -> Car(vin, brandModel, color, bodyType)
            }

            is BodyType.CommercialTruck -> when {
                tankCapacity > 0.0 && batteryCapacity > 0.0 -> object : Truck(vin, brandModel, color, bodyType), CombustionMovable, ElectricMovable {
                    override val tankCapacity: Double = tankCapacity
                    override var fuelLevel: Double = tankCapacity
                    override val batteryCapacity: Double = batteryCapacity
                    override var chargeLevel: Double = batteryCapacity
                    override val range: Double
                        get() = (fuelLevel * 4.0) + (chargeLevel * 3.0)
                }
                tankCapacity > 0.0 -> object : Truck(vin, brandModel, color, bodyType), CombustionMovable {
                    override val tankCapacity: Double = tankCapacity
                    override var fuelLevel: Double = tankCapacity
                    override val range: Double
                        get() = fuelLevel * 4.0
                }
                batteryCapacity > 0.0 -> object : Truck(vin, brandModel, color, bodyType), ElectricMovable {
                    override val batteryCapacity: Double = batteryCapacity
                    override var chargeLevel: Double = batteryCapacity
                    override val range: Double
                        get() = chargeLevel * 3.0
                }
                else -> Truck(vin, brandModel, color, bodyType)
            }

            is BodyType.PublicBus -> when {
                tankCapacity > 0.0 && batteryCapacity > 0.0 -> object : Bus(vin, brandModel, color, bodyType), CombustionMovable, ElectricMovable {
                    override val tankCapacity: Double = tankCapacity
                    override var fuelLevel: Double = tankCapacity
                    override val batteryCapacity: Double = batteryCapacity
                    override var chargeLevel: Double = batteryCapacity
                    override val range: Double
                        get() = (fuelLevel * 4.0) + (chargeLevel * 3.0)
                }
                tankCapacity > 0.0 -> object : Bus(vin, brandModel, color, bodyType), CombustionMovable {
                    override val tankCapacity: Double = tankCapacity
                    override var fuelLevel: Double = tankCapacity
                    override val range: Double
                        get() = fuelLevel * 4.0
                }
                batteryCapacity > 0.0 -> object : Bus(vin, brandModel, color, bodyType), ElectricMovable {
                    override val batteryCapacity: Double = batteryCapacity
                    override var chargeLevel: Double = batteryCapacity
                    override val range: Double
                        get() = chargeLevel * 3.0
                }
                else -> Bus(vin, brandModel, color, bodyType)
            }

            is BodyType.None -> when {
                batteryCapacity > 0.0 -> object : Micromobility(vin, brandModel, color), ElectricMovable {
                    override val batteryCapacity: Double = batteryCapacity
                    override var chargeLevel: Double = batteryCapacity
                    override val range: Double
                        get() = chargeLevel * 20.0
                }
                tankCapacity > 0.0 -> object : Micromobility(vin, brandModel, color), CombustionMovable {
                    override val tankCapacity: Double = tankCapacity
                    override var fuelLevel: Double = tankCapacity
                    override val range: Double
                        get() = fuelLevel * 25.0
                }
                else -> Micromobility(vin, brandModel, color)
            }
        }

        registerVehicle(vehicle)
        return vehicle
    }
}
