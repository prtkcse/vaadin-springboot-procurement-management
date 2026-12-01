package enterprise.sharma.prateek.procureflow.config;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import enterprise.sharma.prateek.procureflow.entity.PurchaseRequest;
import enterprise.sharma.prateek.procureflow.entity.RequestCategory;
import enterprise.sharma.prateek.procureflow.entity.RequestStatus;
import enterprise.sharma.prateek.procureflow.repository.PurchaseRequestRepository;

@Configuration
public class DataInitializer {

	@Bean
	CommandLineRunner initializeData(PurchaseRequestRepository repository) {

		return args -> {

			if (repository.count() > 0) {
				return;
			}

			PurchaseRequest r1 = createRequest("Dell Laptop", RequestCategory.IT_EQUIPMENT, "Rahul Sharma",
					"Engineering", 2, "65000");

			PurchaseRequest r2 = createRequest("IntelliJ IDEA License", RequestCategory.SOFTWARE, "Amit Kumar",
					"Engineering", 5, "18000");

			PurchaseRequest r3 = createRequest("Office Chairs", RequestCategory.FURNITURE, "Priya Singh",
					"Administration", 4, "7500");

			r2.setStatus(RequestStatus.APPROVED);
			r2.setReviewedBy("Demo Manager");
			r2.setReviewComment("Approved");

			r3.setStatus(RequestStatus.REJECTED);
			r3.setReviewedBy("Demo Manager");
			r3.setReviewComment("Budget not available");

			repository.saveAll(List.of(r1, r2, r3));
		};
	}

	private PurchaseRequest createRequest(String item, RequestCategory category, String employee, String department,
			int quantity, String price) {

		PurchaseRequest request = new PurchaseRequest();

		request.setItemName(item);
		request.setCategory(category);
		request.setRequestedBy(employee);
		request.setDepartment(department);
		request.setQuantity(quantity);
		request.setUnitPrice(new BigDecimal(price));

		request.calculateTotal();

		request.setStatus(RequestStatus.PENDING);

		return request;
	}

}
