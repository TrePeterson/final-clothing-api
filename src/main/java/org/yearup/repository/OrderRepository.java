package org.yearup.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.yearup.models.CustomerOrder;

public interface OrderRepository extends JpaRepository<CustomerOrder, Integer>
{
}
