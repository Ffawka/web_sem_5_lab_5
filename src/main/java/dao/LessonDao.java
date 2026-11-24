package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.*;
import model.Lesson;
import model.Lesson_;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.JpaConnector;

import java.util.List;

public class LessonDao {
    private static final Logger logger = LoggerFactory.getLogger(LessonDao.class);

    public List<String> getDaysByAuditoryCount(long count) {
        logger.debug("Поиск дней с количеством аудиторий: {}", count);
        EntityManager em = JpaConnector.getEntityManager();
        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<String> cq = cb.createQuery(String.class);
            Root<Lesson> lesson = cq.from(Lesson.class);

            Expression<Long> distinctAuditoryCount = cb.countDistinct(lesson.get(Lesson_.auditory));

            cq.select(lesson.get(Lesson_.dayOfWeek))
                    .groupBy(lesson.get(Lesson_.dayOfWeek))
                    .having(cb.equal(distinctAuditoryCount, count));

            List<String> result = em.createQuery(cq).getResultList();
            logger.info("Найдено дней: {}", result.size());
            return result;
        } catch (Exception e) {
            logger.error("Ошибка при поиске дней по аудиториям", e);
            throw new DaoException("Не удалось получить список дней", e);
        } finally {
            em.close();
        }
    }

    public void moveFirstLessonsToLast(List<String> days) {
        logger.info("Перенос первых занятий для дней: {}", days);
        EntityManager em = JpaConnector.getEntityManager();
        try {
            em.getTransaction().begin();
            for (String day : days) {
                CriteriaBuilder cb = em.getCriteriaBuilder();
                CriteriaQuery<Lesson> cq = cb.createQuery(Lesson.class);
                Root<Lesson> lesson = cq.from(Lesson.class);

                cq.select(lesson)
                        .where(cb.equal(lesson.get(Lesson_.dayOfWeek), day))
                        .orderBy(cb.asc(lesson.get(Lesson_.lessonOrder)));

                List<Lesson> lessonsOfDay = em.createQuery(cq).getResultList();

                if (!lessonsOfDay.isEmpty()) {
                    int maxOrder = lessonsOfDay.get(lessonsOfDay.size() - 1).getLessonOrder();
                    int firstOrder = lessonsOfDay.get(0).getLessonOrder();
                    for (Lesson l : lessonsOfDay) {
                        if (l.getLessonOrder() == firstOrder) {
                            l.setLessonOrder(++maxOrder);
                            em.merge(l);
                        }
                    }
                }
            }
            em.getTransaction().commit();
            logger.info("Перенос успешно выполнен");
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            logger.error("Ошибка при переносе занятий", e);
            throw new DaoException("Не удалось перенести занятия", e);
        } finally {
            em.close();
        }
    }
}