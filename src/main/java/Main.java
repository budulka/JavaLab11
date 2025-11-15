import models.TaskModel;
import repository.DepartmentRepo;
import repository.TaskRepo;
import repository.WorkerRepo;

import java.io.*;
import java.sql.*;
import java.util.List;
import java.util.Properties;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Main {

    private static final String PROPERTIES_FILE = "src/main/resources/db.properties";

    private static Connection getConnection() throws IOException, SQLException {
        Properties props = new Properties();
        props.load(new FileInputStream(PROPERTIES_FILE));

        String url = props.getProperty("db.url");
        String username = props.getProperty("db.username");
        String password = props.getProperty("db.password");

        return DriverManager.getConnection(url, username, password);
    }

    private static void runSqlScript(Connection connection, String resourcePath) throws IOException, SQLException {
        InputStream inputStream = Main.class.getClassLoader().getResourceAsStream(resourcePath);
        if (inputStream == null) {
            throw new FileNotFoundException("SQL file not found: " + resourcePath);
        }

        String sql = new BufferedReader(new InputStreamReader(inputStream))
                .lines()
                .collect(Collectors.joining("\n"));

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        }
    }

    private static WorkerRepo workerRepository;
    private static TaskRepo taskRepository;
    private static DepartmentRepo departmentRepository;

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) throws SQLException, IOException, ClassNotFoundException {

        var connection = getConnection();

        runSqlScript(connection, "sql/create_tables.sql");
        runSqlScript(connection, "sql/insert_data.sql");

        workerRepository = new WorkerRepo(connection);
        taskRepository = new TaskRepo(connection);
        departmentRepository = new DepartmentRepo(connection);

        runMenuLoop();
    }

    private static void runMenuLoop() {
        boolean running = true;

        while (running) {
            printMenu();
            System.out.print("> ");
            String option = scanner.nextLine().trim();

            switch (option) {
                case "1" -> handleGetAllWorkers();
                case "2" -> handleGetAllTasks();
                case "3" -> handleGetWorkersByDepartment();
                case "4" -> handleAddTask();
                case "5" -> handleGetTasksByWorker();
                case "6" -> handleRemoveWorker();
                case "0" -> {
                    System.out.println("Goodbye!");
                    running = false;
                }
                default -> System.out.println("Unknown option\n");
            }
        }
    }

    private static void printMenu() {
        System.out.println("""
                ==============================
                Database Interactions App
                ==============================
                1. Show all workers
                2. Show all tasks
                3. Show workers by department
                4. Add task
                5. Show tasks by worker
                6. Remove worker
                0. Exit
                ------------------------------
                """);
    }

    private static void handleGetAllWorkers() {
        printArray(workerRepository.getWorkers());
    }

    private static void handleGetAllTasks() {
        printArray(taskRepository.getTasks());
    }

    private static void handleGetWorkersByDepartment() {
        var departments = departmentRepository.getDepartments();
        System.out.println("All departments:");
        printArray(departments);

        System.out.println("Enter department ID: ");
        System.out.print("> ");
        Integer id = readInt();
        if (id == null) return;

        var workers = workerRepository.getWorkersByDepartmentId(id);
        if (workers.isEmpty()) {
            System.out.println("This department has no workers or does not exist.\n");
        }
        printArray(workers);
    }

    private static void handleAddTask() {
        System.out.println("All workers:");
        printArray(workerRepository.getWorkers());

        System.out.println("Enter task description: ");
        System.out.print("> ");
        String description = scanner.nextLine();

        System.out.println("Enter worker ID: ");
        System.out.print("> ");
        Integer workerId = readInt();
        if (workerId == null) return;

        var newTask = new TaskModel(description, workerId);
        boolean ok = taskRepository.addTask(newTask);
        System.out.println(ok ? "Task successfully added\n" : "Failed to add task\n");
    }

    private static void handleGetTasksByWorker() {
        System.out.println("All workers:");
        printArray(workerRepository.getWorkers());

        System.out.println("Enter worker ID: ");
        System.out.print("> ");
        Integer workerId = readInt();
        if (workerId == null) return;

        var tasks = taskRepository.getTasksByWorkerId(workerId);
        if (tasks.isEmpty()) {
            System.out.println("This worker has no tasks or does not exist.\n");
        }
        printArray(tasks);
    }

    private static void handleRemoveWorker() {
        System.out.println("All workers:");
        printArray(workerRepository.getWorkers());

        System.out.println("Enter worker ID to remove: ");
        System.out.print("> ");
        Integer workerId = readInt();
        if (workerId == null) return;

        boolean ok = workerRepository.removeWorker(workerId);
        System.out.println(ok ? "Worker removed\n" : "Worker not removed\n");
    }

    private static Integer readInt() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number!\n");
            return null;
        }
    }

    public static void printArray(List<?> list) {
        list.forEach(System.out::println);
        System.out.println();
    }
}
