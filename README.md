## Databas och testdata

SQL-koden som skapar databasen `gymdb`, tabellerna `instructor` och `workout_class` samt testdata.

```sql
-- Ta bort databasen om den redan finns
DROP DATABASE IF EXISTS gymdb;

-- Skapa databasen
CREATE DATABASE gymdb;

-- Använd databasen
USE gymdb;

-- Skapa instruktörstabellen
CREATE TABLE instructor (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL
);

-- Skapa tabellen för träningspass
CREATE TABLE workout_class (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    weekday VARCHAR(20) NOT NULL,
    start_time TIME NOT NULL,
    max_spots INT NOT NULL CHECK (max_spots > 0),
    instructor_id BIGINT NOT NULL,

    CONSTRAINT fk_workout_instructor
        FOREIGN KEY (instructor_id)
        REFERENCES instructor(id)
);

-- Lägg till instruktörer
INSERT INTO instructor (name, phone) VALUES
    ('Anders Andersson', '0701111111'),
    ('Erik Eriksson', '0702222222'),
    ('Johanna Johansson', '0703333333');

-- Lägg till träningspass
INSERT INTO workout_class
(name, weekday, start_time, max_spots, instructor_id)
VALUES
    ('Yoga', 'Monday', '09:00:00', 20, 1),
    ('Spinning', 'Tuesday', '10:00:00', 15, 1),
    ('Boxning', 'Wednesday', '17:00:00', 12, 2),
    ('Pilates', 'Friday', '18:00:00', 10, 2);
```
---

## SQL-frågor och svar

### Visa träningspass en viss veckodag, sorterade efter starttid

```sql
SELECT *
FROM workout_class
WHERE weekday = 'Monday'
ORDER BY start_time;
```

**Svar:** Yoga på måndagar klockan 09:00.

### Visa träningspass med instruktörens namn (JOIN)

```sql
SELECT
    workout_class.name AS workout_name,
    workout_class.weekday,
    workout_class.start_time,
    instructor.name AS instructor_name
FROM workout_class
JOIN instructor
    ON workout_class.instructor_id = instructor.id;
```

**Svar:**
- Yoga – Anders Andersson
- Spinning – Anders Andersson
- Boxning – Erik Eriksson
- Pilates – Erik Eriksson

### Visa antal pass per instruktör (GROUP BY)

```sql
SELECT
    instructor.name,
    COUNT(workout_class.id) AS antal_pass
FROM instructor
LEFT JOIN workout_class
    ON instructor.id = workout_class.instructor_id
GROUP BY instructor.id, instructor.name;
```

**Svar:**
- Anders Andersson: 2 pass
- Erik Eriksson: 2 pass
- Johanna Johansson: 0 pass

### Visa instruktörer utan pass (LEFT JOIN)

```sql
SELECT instructor.name
FROM instructor
LEFT JOIN workout_class
    ON instructor.id = workout_class.instructor_id
WHERE workout_class.id IS NULL;
```

**Svar:** Johanna Johansson har inga träningspass.

---

## Java-kod

### Instructor.java

```java
package gym;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "instructor")
public class Instructor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String phone;

    @OneToMany(mappedBy = "instructor")
    private List<WorkoutClass> workoutClasses = new ArrayList<>();

    public Instructor() {
    }

    public Instructor(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<WorkoutClass> getWorkoutClasses() {
        return workoutClasses;
    }

    public void setWorkoutClasses(List<WorkoutClass> workoutClasses) {
        this.workoutClasses = workoutClasses;
    }
}
```

### WorkoutClass.java

```java
package gym;

import jakarta.persistence.*;
import java.time.LocalTime;

@Entity
@Table(name = "workout_class")
public class WorkoutClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String weekday;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "max_spots", nullable = false)
    private int maxSpots;

    @ManyToOne
    @JoinColumn(name = "instructor_id", nullable = false)
    private Instructor instructor;

    public WorkoutClass() {
    }

    public WorkoutClass(String name, String weekday,
                        LocalTime startTime, int maxSpots,
                        Instructor instructor) {
        this.name = name;
        this.weekday = weekday;
        this.startTime = startTime;
        this.maxSpots = maxSpots;
        this.instructor = instructor;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getWeekday() {
        return weekday;
    }

    public void setWeekday(String weekday) {
        this.weekday = weekday;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public int getMaxSpots() {
        return maxSpots;
    }

    public void setMaxSpots(int maxSpots) {
        this.maxSpots = maxSpots;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }
}
```

### WorkoutClassRepository.java

```java
package gym;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class WorkoutClassRepository {

    // CREATE - skapa ett nytt träningspass
    public void create(WorkoutClass workoutClass) {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();
            em.persist(workoutClass);
            transaction.commit();

        } catch (RuntimeException e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw e;

        } finally {
            em.close();
        }
    }
    public WorkoutClass findById(Long id) {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();

        try {
            return em.find(WorkoutClass.class, id);

        } finally {
            em.close();
        }
    }
    
    public List<WorkoutClass> findAll() {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();

        try {
            return em.createQuery(
                    "SELECT w FROM WorkoutClass w",
                    WorkoutClass.class
            ).getResultList();

        } finally {
            em.close();
        }
    }
    
    public void update(WorkoutClass workoutClass) {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();
            em.merge(workoutClass);
            transaction.commit();

        } catch (RuntimeException e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw e;

        } finally {
            em.close();
        }
    }
    
    public void delete(Long id) {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();

            WorkoutClass workoutClass = em.find(WorkoutClass.class, id);

            if (workoutClass != null) {
                em.remove(workoutClass);
            }

            transaction.commit();

        } catch (RuntimeException e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw e;

        } finally {
            em.close();
        }
    }
    
    public List<WorkoutClass> findByWeekday(String weekday) {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();

        try {
            return em.createQuery(
                            "SELECT w FROM WorkoutClass w WHERE w.weekday = :weekday",
                            WorkoutClass.class
                    )
                    .setParameter("weekday", weekday)
                    .getResultList();

        } finally {
            em.close();
        }
    }
}
```

### JpaUtil.java

```java
package gym;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

public class JpaUtil {

    private static final HikariDataSource dataSource;
    private static final EntityManagerFactory entityManagerFactory;

    static {
        HikariConfig config = new HikariConfig();

        config.setJdbcUrl(
                System.getenv().getOrDefault(
                        "DB_URL",
                        "jdbc:mysql://localhost:3306/gymdb"
                )
        );

        config.setUsername(
                System.getenv().getOrDefault("DB_USER", "root")
        );

        config.setPassword(
                System.getenv("DB_PASSWORD")
        );

        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setPoolName("GymHikariPool");

        dataSource = new HikariDataSource(config);

        Map<String, Object> properties = new HashMap<>();
        properties.put("jakarta.persistence.nonJtaDataSource", dataSource);

        System.out.println(
                "persistence.xml hittad: " +
                        JpaUtil.class.getClassLoader()
                                .getResource("META-INF/persistence.xml")
        );

        entityManagerFactory =
                Persistence.createEntityManagerFactory("gymPU", properties);
    }

    public static EntityManagerFactory getEntityManagerFactory() {
        return entityManagerFactory;
    }

    public static void close() {
        if (entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }

        if (!dataSource.isClosed()) {
            dataSource.close();
        }
    }
}
```

### Main.java

```java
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
```
