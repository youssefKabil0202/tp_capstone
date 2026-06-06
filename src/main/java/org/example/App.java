package org.example;

import org.example.model.*;
import org.example.repository.ReservationRepository;
import org.example.repository.ReservationRepositoryImpl;
import org.example.repository.SalleRepository;
import org.example.repository.SalleRepositoryImpl;
import org.example.service.ReservationService;
import org.example.service.ReservationServiceImpl;
import org.example.service.SalleService;
import org.example.service.SalleServiceImpl;
import org.example.test.TestScenarios;
import org.example.util.DataInitializer;
import org.example.util.DatabaseMigrationTool;
import org.example.util.PerformanceReport;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        System.out.println("=== APPLICATION DE RÉSERVATION DE SALLES ===");

        // Création de l'EntityManagerFactory
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("gestion-reservations");
        EntityManager em = emf.createEntityManager();

        try {
            // Initialisation des repositories et services
            SalleRepository salleRepository = new SalleRepositoryImpl(em);
            SalleService salleService = new SalleServiceImpl(em, salleRepository);

            ReservationRepository reservationRepository = new ReservationRepositoryImpl(em);
            ReservationService reservationService = new ReservationServiceImpl(em, reservationRepository);

            // Menu principal
            Scanner scanner = new Scanner(System.in);
            boolean exit = false;

            while (!exit) {
                System.out.println("\n=== MENU PRINCIPAL ===");
                System.out.println("1. Initialiser les données de test");
                System.out.println("2. Exécuter les scénarios de test");
                System.out.println("3. Exécuter le script de migration");
                System.out.println("4. Générer un rapport de performance");
                System.out.println("5. Quitter");
                System.out.print("Votre choix: ");

                int choice = scanner.nextInt();
                scanner.nextLine(); // Consommer la nouvelle ligne

                switch (choice) {
                    case 1:
                        // Initialiser les données de test
                        DataInitializer dataInitializer = new DataInitializer(emf);
                        dataInitializer.initializeData();
                        break;

                    case 2:
                        // Exécuter les scénarios de test
                        TestScenarios testScenarios = new TestScenarios(emf, salleService, reservationService);
                        testScenarios.runAllTests();
                        break;

                    case 3:
                        // Exécuter le script de migration
                        System.out.println("Cette fonctionnalité nécessite une base de données externe.");
                        System.out.print("Voulez-vous continuer avec une simulation? (o/n): ");
                        String confirm = scanner.nextLine();

                        if (confirm.equalsIgnoreCase("o")) {
                            System.out.println("Simulation de la migration...");
                            System.out.println("Dans un environnement réel, utilisez la classe DatabaseMigrationTool.");
                            System.out.println("Exemple: DatabaseMigrationTool.main(args);");
                        }
                        break;

                    case 4:
                        // Générer un rapport de performance
                        PerformanceReport performanceReport = new PerformanceReport(emf);
                        performanceReport.runPerformanceTests();
                        break;

                    case 5:
                        // Quitter
                        exit = true;
                        System.out.println("Au revoir !");
                        break;

                    default:
                        System.out.println("Choix invalide. Veuillez réessayer.");
                }
            }

        } finally {
            em.close();
            emf.close();
        }
    }
}
