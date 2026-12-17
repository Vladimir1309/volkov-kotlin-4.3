fun main() {
    println("=== Запуск бизнес-симуляции мультибрендового холдинга «В движении» ===\n")

    // Шаг 1. Инициализация управляющего центра холдинга
    // ID и ИНН организации генерируются автоматически на уровне сопутствующего объекта StateRegistry
    val dlcFleet = Fleet(
        id = StateRegistry.generatePersonId(),
        name = "Холдинг 'В движении'",
        initialBudget = 10000000.0
    )
    // Регистрация юридического лица в глобальном государственном контуре
    StateRegistry.registerSubject(dlcFleet)

    // Шаг 2. Наполнение штата и регистрация контрагентов (Интеграция внутренних классов)
    // Создаем аккаунты User для сотрудников со случайным ID
    val smUser = User(StateRegistry.generatePersonId(), "sales_pro").apply { email = "sales@v-dvizhenii.ru" }
    val amUser = User(StateRegistry.generatePersonId(), "buyer_expert").apply { email = "appraiser@v-dvizhenii.ru" }

    // Конструируем сотрудников внутри неявного контекста dlcFleet (inner class)
    val salesManager = dlcFleet.SalesManager(user = smUser, baseSalary = 80000.0, commissionRate = 0.05).apply { isOnDuty = true }
    val appraiser = dlcFleet.AppraisalManager(user = amUser, baseSalary = 70000.0, commissionRate = 0.04).apply { isOnDuty = true }

    // Помещаем сотрудников в кадровый архив фирмы
    dlcFleet.staff.add(salesManager)
    dlcFleet.staff.add(appraiser)

    // Создаем и регистрируем в Госреестре физических лиц (паспорта генерируются автоматически в init)
    val client1 = NaturalPerson(
        id = StateRegistry.generatePersonId(),
        name = "Иван",
        surname = "Иванов",
        patronymic = "Иванович",
        passport = StateRegistry.generatePassport(),
        address = "г. Москва, ул. Ленина, д. 5"
    ).apply { budget = 3000000.0 }

    val client2 = NaturalPerson(
        id = StateRegistry.generatePersonId(),
        name = "Петр",
        surname = "Петров",
        patronymic = null,
        passport = StateRegistry.generatePassport(),
        address = "г. Санкт-Петербург, ул. Новая, д. 12"
    ).apply { budget = 500000.0 }

    // Создаем корпоративного клиента (Юрлицо)
    val corporateClient = LegalPerson(
        id = StateRegistry.generatePersonId(),
        name = "ООО ЛогистикГрупп",
        inn = StateRegistry.generateINN()
    )

    // Снабжаем юрлицо финансовыми ролями Payer/Payee через анонимное выражение
    val corporatePayer = object : Person(corporateClient.id, corporateClient.name), Payer, Payee {
        var balance = 5000000.0
        override fun withdraw(amount: Double) { balance -= amount }
        override fun deposit(amount: Double) { balance += amount }
    }

    // Вносим субъектов во внешний Госреестр
    StateRegistry.registerSubject(client1)
    StateRegistry.registerSubject(client2)
    StateRegistry.registerSubject(corporatePayer)

    // Привязываем цифровые аккаунты пользователей к реестру для проверки Proxy-геттеров
    val c1User = User(client1.id, "ivan_cool")
    val corpUser = User(corporateClient.id, "logistic_group")
    dlcFleet.clients.add(c1User)
    dlcFleet.clients.add(corpUser)

    // Шаг 3. Динамическая сборка модификаций ТС фабрикой Госреестра
    // VIN-коды генерируются автоматически внутри assembleVehicle через companion object реестра
    val hybridVin = StateRegistry.generateVIN()
    val truckVin = StateRegistry.generateVIN()
    val bikeVin = StateRegistry.generateVIN()

    // Фабрика собирает анонимные объекты ТС на лету, подмешивая нужные интерфейсы двигателей
    val newHybridCar = StateRegistry.assembleVehicle(hybridVin, Model.Hyundai.TUCSON, Color.BLACK, BodyType.PassengerCar.SUV, tankCapacity = 50.0, batteryCapacity = 15.0)
    val commercialTruck = StateRegistry.assembleVehicle(truckVin, Model.Kamaz.KAMAZ_5490, Color.WHITE, BodyType.CommercialTruck.VAN, tankCapacity = 400.0)
    val oldBicycle = StateRegistry.assembleVehicle(bikeVin, Model.Lada.GRANTA, Color.SILVER, BodyType.None) // Легкий безмоторный транспорт

    // Устанавливаем базовые права собственности в Госреестре
    StateRegistry.setOwner(hybridVin, dlcFleet.id)       // Гибрид принадлежит дилеру
    StateRegistry.setOwner(truckVin, dlcFleet.id)        // Тягач принадлежит дилеру
    StateRegistry.setOwner(bikeVin, client2.id)          // Велосипед изначально принадлежит Петру (Клиент 2)

    // Шаг 4. Формирование коммерческой витрины холдинга (Динамическое профилирование)
    // Фабрика addStockCard проверяет интерфейс Bearing и навешивает контракты Rentable/Leasable через анонимные StockItem
    val hybridCard = createStockItem(hybridVin, 2500000.0, BodyType.PassengerCar.SUV)
    val truckCard = createStockItem(truckVin, 6000000.0, BodyType.CommercialTruck.VAN)

    dlcFleet.addStockCard(hybridCard)
    dlcFleet.addStockCard(truckCard)

    // Шаг 5. Техническая экспертиза подержанного имущества (Тест оценщика)
    println("--- [Тест] Экспертиза и расчет износа ТС специалистом по выкупу ---")
    // Устанавливаем пробег и паспортную стоимость грузовика
    commercialTruck.price = 4000000.0
    if (commercialTruck is Movable) commercialTruck.mileage = 150000.0

    // Проводим оценку
    val appraisedTruckPrice = appraiser.calculateAppraisalValue(commercialTruck)
    println("Оценка грузовика (Паспорт: 4 млн, Пробег: 150к): $appraisedTruckPrice руб. (Ожидается: 2800000.0)")

    oldBicycle.price = 80000.0
    val appraisedBicyclePrice = appraiser.calculateAppraisalValue(oldBicycle)
    println("Оценка безмоторного велосипеда (Паспорт: 80к): $appraisedBicyclePrice руб. (Ожидается: 40000.0)")
    println("------------------------------------------------------------------\n")

    // Шаг 6. Оркестрация безвозвратных сделок и монетизация C2C-посредничества
    // Сценарий 1: Прямая B2C-продажа нового гибрида со склада Клиенту №1 (Ивану)
    val b2cOrder = Order.SaleOrder(payer = client1, payee = dlcFleet, stockItem = hybridCard, agents = listOf(salesManager))
    dlcFleet.makeDeal(b2cOrder)

    // Сценарий 2: Посредническая C2C-сделка. Петр (Client2) продает свой велосипед Ивану (Client1) за 80 000 руб.
    // Инженерный маневр: генерируем фиктивную транзитную карточку StockItem на лету в аргументах
    val c2cOrder = Order.SaleOrder(
        payer = client1,
        payee = client2,
        stockItem = object : StockItem(bikeVin, 80000.0) {},
        agents = listOf(salesManager)
    )
    dlcFleet.makeDeal(c2cOrder)

    // Шаг 7. Активация шеринговых сервисов проката и лизинга
    // Сценарий 3: Почасовой краткосрочный прокат (Петр арендует проданный гибрид на 5 часов у фирмы)
    hybridCard.status = OperationalStatus.AVAILABLE // сбрасываем статус витрины для теста
    val rentOrder = Order.RentalOrder(payer = client2, stockItem = hybridCard, agents = listOf(salesManager), hours = 5)
    dlcFleet.makeDeal(rentOrder)

    // Сценарий 4: Долгосрочный посуточный лизинг тягача КамАЗ корпоративному клиенту на 30 дней
    val leaseOrder = Order.LeasingOrder(payer = corporatePayer, stockItem = truckCard, agents = listOf(salesManager), days = 30)
    dlcFleet.makeDeal(leaseOrder)

    // Шаг 8. Фискальный ERP-аудит холдинга и расчет заработной платы персонала
    // Метод printFinancialReport выполняет деструктуризацию кортежа Triple
    dlcFleet.printFinancialReport()

    println("\n=== Проверка финансовой консистентности по итогам симуляции ===")
    // Расчет кассы: 10 млн (старт) + 2.5 млн (B2C) + 4000 (C2C комиссия 5% от 80к) + 12500 (прокат) + 900000 (лизинг) = 13 416 500.0
    println("Итоговый баланс кассы Fleet: ${dlcFleet.budget} руб. (Ожидается: 13416500.0)")

    println("\nРасчет зарплатной ведомости персонала за текущий месяц:")
    // SalesManager успешно провел все 4 ордера. dealsCount = 4
    // Формула: 80000.0 + (4 * 50000.0 * 0.05) = 90000.0 руб.
    val salesPay = salesManager.calculateMonthlyPay()
    println("Сотрудник ${smUser.shortName} (SalesManager) заработал: $salesPay руб. (Ожидается: 90000.0)")
    println("=========================================================================")
}
