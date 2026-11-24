package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.*;
import model.Discipline;
import model.Lesson;
import model.Lesson_;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.JpaConnector;

import java.util.List;

public class DisciplineDao {
    private static final Logger logger = LoggerFactory.getLogger(DisciplineDao.class);

    public List<Discipline> getDisciplinesByGroup(int groupId) {
        logger.debug("Поиск дисциплин для группы ID={}", groupId);
        EntityManager em = JpaConnector.getEntityManager();
        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Discipline> cq = cb.createQuery(Discipline.class);

            Root<Lesson> lesson = cq.from(Lesson.class);
            Join<Lesson, Discipline> disciplineJoin = lesson.join(Lesson_.discipline);

            cq.select(disciplineJoin)
                    .distinct(true)
                    .where(cb.equal(lesson.get(Lesson_.studentGroup).get("id"), groupId))
                    .orderBy(cb.asc(disciplineJoin.get("name")));

            List<Discipline> result = em.createQuery(cq).getResultList();
            logger.info("Найдено дисциплин для группы {}: {}", groupId, result.size());
            return result;
        } catch (Exception e) {
            logger.error("Ошибка получения дисциплин группы", e);
            throw new DaoException("Не удалось получить дисциплины группы", e);
        } finally {
            em.close();
        }
    }

    public Discipline findById(int id) {
        EntityManager em = JpaConnector.getEntityManager();
        try {
            return em.find(Discipline.class, id);
        } catch (Exception e) {
            logger.error("Ошибка поиска дисциплины по ID", e);
            throw new DaoException("Не удалось найти дисциплину", e);
        } finally {
            em.close();
        }
    }
}