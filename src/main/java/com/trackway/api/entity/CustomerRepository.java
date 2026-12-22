package com.trackway.api.entity;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, Long>{
	
		
	@Query(value="SELECT * FROM trackway.customer WHERE email = :email",  nativeQuery = true)
	public Customer customerByEmail(@Param("email") String email);


}
