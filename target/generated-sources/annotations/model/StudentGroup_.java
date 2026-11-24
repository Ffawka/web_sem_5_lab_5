package model;

import jakarta.annotation.Generated;
import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.SingularAttribute;
import jakarta.persistence.metamodel.StaticMetamodel;

@StaticMetamodel(StudentGroup.class)
@Generated("org.hibernate.jpamodelgen.JPAMetaModelEntityProcessor")
public abstract class StudentGroup_ {

	
	/**
	 * @see model.StudentGroup#studentsCount
	 **/
	public static volatile SingularAttribute<StudentGroup, Integer> studentsCount;
	
	/**
	 * @see model.StudentGroup#id
	 **/
	public static volatile SingularAttribute<StudentGroup, Integer> id;
	
	/**
	 * @see model.StudentGroup
	 **/
	public static volatile EntityType<StudentGroup> class_;
	
	/**
	 * @see model.StudentGroup#groupNumber
	 **/
	public static volatile SingularAttribute<StudentGroup, String> groupNumber;

	public static final String STUDENTS_COUNT = "studentsCount";
	public static final String ID = "id";
	public static final String GROUP_NUMBER = "groupNumber";

}

