package enterprise.sharma.prateek.procureflow.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import enterprise.sharma.prateek.procureflow.entity.PurchaseRequest;
import enterprise.sharma.prateek.procureflow.entity.RequestStatus;

public interface PurchaseRequestRepository extends JpaRepository<PurchaseRequest, Long> {

	List<PurchaseRequest> findByStatus(RequestStatus status);

	List<PurchaseRequest> findByRequestedByIgnoreCase(String requestedBy);

	long countByStatus(RequestStatus status);

	@Query("""
			    SELECT COALESCE(SUM(p.totalAmount), 0)
			    FROM PurchaseRequest p
			    WHERE p.status = :status
			""")
	BigDecimal getTotalAmountByStatus(RequestStatus status);

}
