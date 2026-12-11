
package gym;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class WorkoutClassRepository {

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
