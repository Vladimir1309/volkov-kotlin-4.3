abstract class Vehicle(
    val vin: String = StateRegistry.generateVIN(),
    val brandModel: Model,
    var color: Color,
    var price: Double = 0.0
) : Movable {
    var ownerId: Int? = null
    override var mileage: Double = 0.0
}

abstract class EnclosedVehicle(
    vin: String,
    brandModel: Model,
    color: Color,
    override val bodyType: BodyType
) : Vehicle(vin, brandModel, color), Bearing

abstract class OpenVehicle(
    vin: String,
    brandModel: Model,
    color: Color
) : Vehicle(vin, brandModel, color)

open class Micromobility(
    vin: String = StateRegistry.generateVIN(),
    brandModel: Model,
    color: Color
) : OpenVehicle(vin, brandModel, color) {
    override val range: Double = Double.MAX_VALUE
}

open class Car(
    vin: String = StateRegistry.generateVIN(),
    brandModel: Model,
    color: Color,
    override val bodyType: BodyType.PassengerCar
) : EnclosedVehicle(vin, brandModel, color, bodyType) {
    override val range: Double = 0.0
}

open class Truck(
    vin: String = StateRegistry.generateVIN(),
    brandModel: Model,
    color: Color,
    override val bodyType: BodyType.CommercialTruck
) : EnclosedVehicle(vin, brandModel, color, bodyType) {
    override val range: Double = 0.0
}

open class Bus(
    vin: String = StateRegistry.generateVIN(),
    brandModel: Model,
    color: Color,
    override val bodyType: BodyType.PublicBus
) : EnclosedVehicle(vin, brandModel, color, bodyType) {
    override val range: Double = 0.0
}

open class StockItem(
    val vehicleVin: String,
    initialPrice: Double
) {
    var price: Double = 1.0
        set(value) {
            if (value > 0.0) {
                field = value
            } else {
                println("Ошибка: некорректная цена")
            }
        }

    var status: OperationalStatus = OperationalStatus.AVAILABLE

    val brand: String
        get() {
            val vehicle = StateRegistry.findVehicleByVin(vehicleVin) ?: return ""
            return vehicle.brandModel.javaClass.simpleName
        }

    val brandModel: Model?
        get() = StateRegistry.findVehicleByVin(vehicleVin)?.brandModel

    val color: Color?
        get() = StateRegistry.findVehicleByVin(vehicleVin)?.color

    val ownerId: Int?
        get() = StateRegistry.findVehicleByVin(vehicleVin)?.ownerId

    init {
        price = initialPrice
    }
}

fun createStockItem(vehicleVin: String, price: Double, bodyType: BodyType): StockItem {
    return when (bodyType) {
        is BodyType.PassengerCar -> object : StockItem(vehicleVin, price), Rentable, Leasable {}
        is BodyType.CommercialTruck, is BodyType.PublicBus -> object : StockItem(vehicleVin, price), Leasable {}
        is BodyType.None -> object : StockItem(vehicleVin, price), Rentable {}
    }
}
