package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import model.Role;
import model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import util.JpaConnector;
import util.PasswordUtil;

import java.time.LocalDateTime;
import java.util.List;

public class UserDao {

    private static final Logger logger = LoggerFactory.getLogger(UserDao.class);

    public User findByLogin(String login) {
        EntityManager em = JpaConnector.getEntityManager();
        try {
            TypedQuery<User> q = em.createQuery(
                    "SELECT u FROM User u WHERE u.login = :login", User.class);
            q.setParameter("login", login);
            List<User> r = q.getResultList();
            return r.isEmpty() ? null : r.get(0);
        } catch (Exception e) {
            logger.error("Ошибка поиска пользователя по логину", e);
            throw new DaoException("Не удалось найти пользователя", e);
        } finally {
            em.close();
        }
    }

    public User createUser(String login, String rawPassword, Role role) {
        EntityManager em = JpaConnector.getEntityManager();
        try {
            em.getTransaction().begin();
            String salt = PasswordUtil.generateSalt();
            String hash = PasswordUtil.hash(rawPassword, salt);

            User user = new User();
            user.setLogin(login);
            user.setSalt(salt);
            user.setPasswordHash(hash);
            user.setRole(role);
            user.setRegistrationDate(LocalDateTime.now());

            em.persist(user);
            em.getTransaction().commit();
            return user;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            logger.error("Ошибка создания пользователя", e);
            throw new DaoException("Не удалось создать пользователя", e);
        } finally {
            em.close();
        }
    }
}