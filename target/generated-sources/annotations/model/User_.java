package model;

import jakarta.annotation.Generated;
import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;
import java.time.LocalDateTime;

@StaticMetamodel(User.class)
@Generated("org.hibernate.jpamodelgen.JPAMetaModelEntityProcessor")
public abstract class User_ {

	
	/**
	 * @see model.User#salt
	 **/
	public static volatile SingularAttribute<User, String> salt;
	
	/**
	 * @see model.User#role
	 **/
	public static volatile SingularAttribute<User, Role> role;
	
	/**
	 * @see model.User#registrationDate
	 **/
	public static volatile SingularAttribute<User, LocalDateTime> registrationDate;
	
	/**
	 * @see model.User#id
	 **/
	public static volatile SingularAttribute<User, Integer> id;
	
	/**
	 * @see model.User#login
	 **/
	public static volatile SingularAttribute<User, String> login;
	
	/**
	 * @see model.User
	 **/
	public static volatile EntityType<User> class_;
	
	/**
	 * @see model.User#passwordHash
	 **/
	public static volatile SingularAttribute<User, String> passwordHash;

	public static final String SALT = "salt";
	public static final String ROLE = "role";
	public static final String REGISTRATION_DATE = "registrationDate";
	public static final String ID = "id";
	public static final String LOGIN = "login";
	public static final String PASSWORD_HASH = "passwordHash";

}

