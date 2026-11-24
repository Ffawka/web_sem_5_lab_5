package model;

import jakarta.annotation.Generated;
import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@StaticMetamodel(Lesson.class)
@Generated("org.hibernate.jpamodelgen.JPAMetaModelEntityProcessor")
public abstract class Lesson_ {

	
	/**
	 * @see model.Lesson#dayOfWeek
	 **/
	public static volatile SingularAttribute<Lesson, String> dayOfWeek;
	
	/**
	 * @see model.Lesson#teacher
	 **/
	public static volatile SingularAttribute<Lesson, Teacher> teacher;
	
	/**
	 * @see model.Lesson#auditory
	 **/
	public static volatile SingularAttribute<Lesson, String> auditory;
	
	/**
	 * @see model.Lesson#lessonOrder
	 **/
	public static volatile SingularAttribute<Lesson, Integer> lessonOrder;
	
	/**
	 * @see model.Lesson#name
	 **/
	public static volatile SingularAttribute<Lesson, String> name;
	
	/**
	 * @see model.Lesson#studentGroup
	 **/
	public static volatile SingularAttribute<Lesson, StudentGroup> studentGroup;
	
	/**
	 * @see model.Lesson#id
	 **/
	public static volatile SingularAttribute<Lesson, Integer> id;
	
	/**
	 * @see model.Lesson#discipline
	 **/
	public static volatile SingularAttribute<Lesson, Discipline> discipline;
	
	/**
	 * @see model.Lesson
	 **/
	public static volatile EntityType<Lesson> class_;

	public static final String DAY_OF_WEEK = "dayOfWeek";
	public static final String TEACHER = "teacher";
	public static final String AUDITORY = "auditory";
	public static final String LESSON_ORDER = "lessonOrder";
	public static final String NAME = "name";
	public static final String STUDENT_GROUP = "studentGroup";
	public static final String ID = "id";
	public static final String DISCIPLINE = "discipline";

}

