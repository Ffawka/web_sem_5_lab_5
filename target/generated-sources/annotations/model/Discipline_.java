package model;

import jakarta.annotation.Generated;
import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.ListAttribute;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@StaticMetamodel(Discipline.class)
@Generated("org.hibernate.jpamodelgen.JPAMetaModelEntityProcessor")
public abstract class Discipline_ {

	
	/**
	 * @see model.Discipline#hoursCount
	 **/
	public static volatile SingularAttribute<Discipline, Integer> hoursCount;
	
	/**
	 * @see model.Discipline#teachers
	 **/
	public static volatile ListAttribute<Discipline, Teacher> teachers;
	
	/**
	 * @see model.Discipline#name
	 **/
	public static volatile SingularAttribute<Discipline, String> name;
	
	/**
	 * @see model.Discipline#id
	 **/
	public static volatile SingularAttribute<Discipline, Integer> id;
	
	/**
	 * @see model.Discipline
	 **/
	public static volatile EntityType<Discipline> class_;

	public static final String HOURS_COUNT = "hoursCount";
	public static final String TEACHERS = "teachers";
	public static final String NAME = "name";
	public static final String ID = "id";

}

