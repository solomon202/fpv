package Dron.FPV;

import java.util.Scanner;

public class DroneController {
    
    // Состояния дрона  переменные
    private boolean isPoweredOn;
    private double altitude; // в метрах
    private double batteryLevel; // в процентах
    private double[] position; // x, y координаты
    private boolean isFlying;
    
    // Константы,
    private static final double MAX_ALTITUDE = 120.0; // максимальная высота в метрах
    private static final double BATTERY_DRAIN_RATE = 0.1; // расход батареи в %/сек
    //конструктор устанавливает  начальные переменные 
    public DroneController() {
        this.isPoweredOn = false;
        this.altitude = 0.0;
        this.batteryLevel = 100.0;
        this.position = new double[]{0.0, 0.0};
        this.isFlying = false;
    }
    
    // Включение дрона проверка тумблера
    public void powerOn() {
    	//если не фальшь то дрон уже включен  
        if (!isPoweredOn) {
            isPoweredOn = true;
            System.out.println("Дрон включен. Батарея: " + batteryLevel + "%");
        } else {
            System.out.println("Дрон уже включен");
        }
    }
    
    // Выключение дрона проверка тумблера ток на тумблере 
    public void powerOff() {
        if (isPoweredOn) {
            if (isFlying) {
                emergencyLanding();
            }
            isPoweredOn = false;
            System.out.println("Дрон выключен");
        } else {
            System.out.println("Дрон уже выключен");
        }
    }
    
    // Взлет
    public void takeOff() {
        if (isPoweredOn && !isFlying) {
            if (batteryLevel > 20.0) { // Минимальный уровень батареи для взлета
                isFlying = true;
                altitude = 1.0; // Взлетаем на 1 метр
                System.out.println("Дрон взлетел. Текущая высота: " + altitude + "м");
            } else {
                System.out.println("Недостаточно заряда батареи для взлета");
            }
        } else if (!isPoweredOn) {
            System.out.println("Дрон выключен. Сначала включите его.");
        } else {
            System.out.println("Дрон уже в полете");
        }
    }
    
    // Посадка
    public void land() {
        if (isPoweredOn && isFlying) {
            altitude = 0.0;
            isFlying = false;
            System.out.println("Дрон приземлился");
        } else if (!isFlying) {
            System.out.println("Дрон уже на земле");
        }
    }
    
    // Аварийная посадка
    private void emergencyLanding() {
        altitude = 0.0;
        isFlying = false;
        System.out.println("!!! АВАРИЙНАЯ ПОСАДКА !!!");
    }
    
    // Изменение высоты
    public void changeAltitude(double delta) {
        if (isPoweredOn && isFlying) {
            double newAltitude = altitude + delta;
            if (newAltitude <= 0) {
                land();
            } else if (newAltitude > MAX_ALTITUDE) {
                altitude = MAX_ALTITUDE;
                System.out.println("Достигнута максимальная высота: " + MAX_ALTITUDE + "м");
            } else {
                altitude = newAltitude;
                System.out.println("Высота изменена. Текущая высота: " + altitude + "м");
            }
            drainBattery(Math.abs(delta) * BATTERY_DRAIN_RATE);
        } else if (!isFlying) {
            System.out.println("Дрон не в полете. Сначала взлетитe.");
        }
    }
    
    // Движение вперед/назад
    public void moveForward(double distance) {
        if (isPoweredOn && isFlying) {
            position[0] += distance;
            System.out.println("Дрон переместился вперед на " + distance + "м");
            System.out.println("Текущая позиция: X=" + position[0] + ", Y=" + position[1]);
            drainBattery(Math.abs(distance) * BATTERY_DRAIN_RATE);
        }
    }
    
    // Движение влево/вправо
    public void moveRight(double distance) {
        if (isPoweredOn && isFlying) {
            position[1] += distance;
            System.out.println("Дрон переместился вправо на " + distance + "м");
            System.out.println("Текущая позиция: X=" + position[0] + ", Y=" + position[1]);
            drainBattery(Math.abs(distance) * BATTERY_DRAIN_RATE);
        }
    }
    
    // Расход батареи
    private void drainBattery(double amount) {
        batteryLevel -= amount;
        if (batteryLevel <= 0) {
            batteryLevel = 0;
            emergencyLanding();
            System.out.println("Батарея разряжена!");
        } else if (batteryLevel < 15.0) {
            System.out.println("Внимание! Низкий заряд батареи: " + batteryLevel + "%");
        }
    }
    
    // Зарядка батареи
    public void chargeBattery() {
        if (!isPoweredOn) {
            batteryLevel = 100.0;
            System.out.println("Батарея заряжена до 100%");
        } else {
            System.out.println("Сначала выключите дрон для зарядки");
        }
    }
    
    // Получение текущего состояния
    public void printStatus() {
        System.out.println("\n=== Состояние дрона ===");
        System.out.println("Питание: " + (isPoweredOn ? "ВКЛ" : "ВЫКЛ"));
        System.out.println("Режим: " + (isFlying ? "ПОЛЕТ" : "НА ЗЕМЛЕ"));
        System.out.println("Высота: " + altitude + "м");
        System.out.println("Позиция: X=" + position[0] + ", Y=" + position[1]);
        System.out.println("Батарея: " + batteryLevel + "%");
        System.out.println("======================\n");
    }
    
    // Главное меню управления
    public static void main(String[] args) {
        DroneController drone = new DroneController();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        
        System.out.println("=== Система управления дроном ===");
       //датчик какой нажат 5
        while (running) {
            System.out.println("\nВыберите действие:");
            System.out.println("1 - Включить дрон");
            System.out.println("2 - Выключить дрон");
            System.out.println("3 - Взлет");
            System.out.println("4 - Посадка");
            System.out.println("5 - Подняться выше");
            System.out.println("6 - Опуститься ниже");
            System.out.println("7 - Движение вперед");
            System.out.println("8 - Движение вправо");
            System.out.println("9 - Зарядить батарею");
            System.out.println("10 - Показать состояние");
            System.out.println("0 - Выход");
            System.out.print("> ");
            
            int choice = scanner.nextInt();
            
            switch (choice) {
                case 1:
                    drone.powerOn();
                    break;
                case 2:
                    drone.powerOff();
                    break;
                case 3:
                    drone.takeOff();
                    break;
                case 4:
                    drone.land();
                    break;
                case 5:
                    System.out.print("На сколько метров подняться? ");
                    double up = scanner.nextDouble();
                    drone.changeAltitude(up);
                    break;
                case 6:
                    System.out.print("На сколько метров опуститься? ");
                    double down = scanner.nextDouble();
                    drone.changeAltitude(-down);
                    break;
                case 7:
                    System.out.print("Расстояние вперед (м)? ");
                    double forward = scanner.nextDouble();
                    drone.moveForward(forward);
                    break;
                case 8:
                    System.out.print("Расстояние вправо (м)? ");
                    double right = scanner.nextDouble();
                    drone.moveRight(right);
                    break;
                case 9:
                    drone.chargeBattery();
                    break;
                case 10:
                    drone.printStatus();
                    break;
                case 0:
                    running = false;
                    if (drone.isPoweredOn) {
                        drone.powerOff();
                    }
                    System.out.println("Программа завершена");
                    break;
                default:
                    System.out.println("Неверный выбор");
            }
        }
        
        scanner.close();
    }
}