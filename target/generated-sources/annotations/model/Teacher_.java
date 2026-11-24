package model;

import jakarta.annotation.Generated;
import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.ListAttribute;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@StaticMetamodel(Teacher.class)
@Generated("org.hibernate.jpamodelgen.JPAMetaModelEntityProcessor")
public abstract class Teacher_ {

	
	/**
	 * @see model.Teacher#lastName
	 **/
	public static volatile SingularAttribute<Teacher, String> lastName;
	
	/**
	 * @see model.Teacher#disciplines
	 **/
	public static volatile ListAttribute<Teacher, Discipline> disciplines;
	
	/**
	 * @see model.Teacher#id
	 **/
	public static volatile SingularAttribute<Teacher, Integer> id;
	
	/**
	 * @see model.Teacher
	 **/
	public static volatile EntityType<Teacher> class_;

	public static final String LAST_NAME = "lastName";
	public static final String DISCIPLINES = "disciplines";
	public static final String ID = "id";

}

