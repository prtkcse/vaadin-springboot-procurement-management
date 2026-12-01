package enterprise.sharma.prateek.procureflow.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import enterprise.sharma.prateek.procureflow.entity.PurchaseRequest;
import enterprise.sharma.prateek.procureflow.entity.RequestStatus;
import enterprise.sharma.prateek.procureflow.repository.PurchaseRequestRepository;

@Service
@Transactional
public class PurchaseRequestService {

	private final PurchaseRequestRepository repository;

	public PurchaseRequestService(PurchaseRequestRepository repository) {
		this.repository = repository;
	}

	public PurchaseRequest createRequest(PurchaseRequest request) {

		request.calculateTotal();

		request.setStatus(RequestStatus.PENDING);

		return repository.save(request);
	}

	@Transactional(readOnly = true)
	public List<PurchaseRequest> findAll() {
		return repository.findAll();
	}

	@Transactional(readOnly = true)
	public List<PurchaseRequest> findByStatus(RequestStatus status) {
		return repository.findByStatus(status);
	}

	@Transactional(readOnly = true)
	public List<PurchaseRequest> findByEmployee(String employee) {
		return repository.findByRequestedByIgnoreCase(employee);
	}

	@Transactional(readOnly = true)
	public long getTotalRequests() {
		return repository.count();
	}

	@Transactional(readOnly = true)
	public long getPendingRequests() {
		return repository.countByStatus(RequestStatus.PENDING);
	}

	@Transactional(readOnly = true)
	public long getApprovedRequests() {
		return repository.countByStatus(RequestStatus.APPROVED);
	}

	@Transactional(readOnly = true)
	public long getRejectedRequests() {
		return repository.countByStatus(RequestStatus.REJECTED);
	}

	@Transactional(readOnly = true)
	public BigDecimal getApprovedExpenditure() {
		return repository.getTotalAmountByStatus(RequestStatus.APPROVED);
	}

	public PurchaseRequest approveRequest(Long requestId, String manager, String comment) {

		PurchaseRequest request = getPendingRequest(requestId);

		request.setStatus(RequestStatus.APPROVED);
		request.setReviewedBy(manager);
		request.setReviewComment(comment);
		request.setReviewedAt(LocalDateTime.now());

		return repository.save(request);
	}

	public PurchaseRequest rejectRequest(Long requestId, String manager, String comment) {

		if (comment == null || comment.isBlank()) {
			throw new IllegalArgumentException("A rejection reason is required");
		}

		PurchaseRequest request = getPendingRequest(requestId);

		request.setStatus(RequestStatus.REJECTED);
		request.setReviewedBy(manager);
		request.setReviewComment(comment);
		request.setReviewedAt(LocalDateTime.now());

		return repository.save(request);
	}

	private PurchaseRequest getPendingRequest(Long requestId) {

		PurchaseRequest request = repository.findById(requestId)
				.orElseThrow(() -> new IllegalArgumentException("Purchase request not found: " + requestId));

		if (request.getStatus() != RequestStatus.PENDING) {
			throw new IllegalStateException("Only pending requests can be reviewed");
		}

		return request;
	}

}
