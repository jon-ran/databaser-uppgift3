
package gym;

import java.time.LocalTime;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        WorkoutClassRepository repository = new WorkoutClassRepository();

        try {
            System.out.println("=== CREATE ===");

            WorkoutClass newClass = new WorkoutClass(
                    "Crossfit",
                    "Thursday",
                    LocalTime.of(16, 0),
                    18,
                    null
            );

            Instructor instructor = findInstructor(1L);

            newClass.setInstructor(instructor);

            repository.create(newClass);

            System.out.println("Nytt pass skapat: " + newClass.getName());


            System.out.println("\n=== FIND BY ID ===");

            WorkoutClass foundClass = repository.findById(newClass.getId());

            if (foundClass != null) {
                System.out.println("Hittade pass: " + foundClass.getName());
            }


            System.out.println("\n=== FIND ALL ===");

            List<WorkoutClass> allClasses = repository.findAll();

            for (WorkoutClass workoutClass : allClasses) {
                System.out.println(
                        workoutClass.getId() + " - " +
                                workoutClass.getName() + " - " +
                                workoutClass.getWeekday()
                );
            }


            System.out.println("\n=== UPDATE ===");

            foundClass.setName("Crossfit Advanced");
            repository.update(foundClass);

            System.out.println("Passet har uppdaterats.");


            System.out.println("\n=== FIND BY WEEKDAY ===");

            List<WorkoutClass> thursdayClasses =
                    repository.findByWeekday("Thursday");

            for (WorkoutClass workoutClass : thursdayClasses) {
                System.out.println(workoutClass.getName());
            }


            System.out.println("\n=== DELETE ===");

            repository.delete(newClass.getId());

            System.out.println("Passet har tagits bort.");

        } finally {
            JpaUtil.close();
        }
    }

    private static Instructor findInstructor(Long id) {
        var em = JpaUtil.getEntityManagerFactory().createEntityManager();

        try {
            return em.find(Instructor.class, id);
        } finally {
            em.close();
        }
    }
}
