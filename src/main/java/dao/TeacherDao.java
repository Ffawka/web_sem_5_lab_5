package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.*;
import model.Lesson;
import model.Lesson_;
import model.Teacher;
import model.Discipline;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.JpaConnector;

import java.util.List;

public class TeacherDao {
    private static final Logger logger = LoggerFactory.getLogger(TeacherDao.class);

    public List<Teacher> getActiveTeachers(String day, String auditory) {
        logger.debug("Поиск преподавателей: день={}, аудитория={}", day, auditory);
        EntityManager em = JpaConnector.getEntityManager();
        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Teacher> cq = cb.createQuery(Teacher.class);
            Root<Lesson> lesson = cq.from(Lesson.class);
            Join<Lesson, Teacher> teacherJoin = lesson.join(Lesson_.teacher);

            Predicate dayPredicate = cb.equal(lesson.get(Lesson_.dayOfWeek), day);
            Predicate auditoryPredicate = cb.equal(lesson.get(Lesson_.auditory), auditory);

            cq.select(teacherJoin)
                    .distinct(true)
                    .where(cb.and(dayPredicate, auditoryPredicate));

            List<Teacher> result = em.createQuery(cq).getResultList();
            logger.info("Найдено преподавателей: {}", result.size());
            return result;
        } catch (Exception e) {
            logger.error("Ошибка при поиске преподавателей", e);
            throw new DaoException("Не удалось получить список преподавателей", e);
        } finally {
            em.close();
        }
    }

    public void assignTeacherToDiscipline(int teacherId, int disciplineId) {
        logger.info("Назначение преподавателя ID={} на дисциплину ID={}", teacherId, disciplineId);
        EntityManager em = JpaConnector.getEntityManager();
        try {
            em.getTransaction().begin();
            Teacher teacher = em.find(Teacher.class, teacherId);
            Discipline discipline = em.find(Discipline.class, disciplineId);
            if (teacher != null && discipline != null && !teacher.getDisciplines().contains(discipline)) {
                teacher.getDisciplines().add(discipline);
                em.merge(teacher);
                logger.info("Назначение прошло успешно");
            } else {
                logger.warn("Преподаватель или дисциплина не найдены, либо связь уже существует");
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            logger.error("Ошибка при назначении преподавателя", e);
            throw new DaoException("Не удалось назначить преподавателя на дисциплину", e);
        } finally {
            em.close();
        }
    }
}