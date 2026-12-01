package enterprise.sharma.prateek.procureflow.view;

import java.math.BigDecimal;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;

import enterprise.sharma.prateek.procureflow.entity.PurchaseRequest;
import enterprise.sharma.prateek.procureflow.entity.RequestCategory;
import enterprise.sharma.prateek.procureflow.service.PurchaseRequestService;

public class RequestFormDialog extends Dialog {

	private final PurchaseRequestService service;

	private final Binder<PurchaseRequest> binder = new Binder<>(PurchaseRequest.class);

	private final TextField itemName = new TextField("Item Name");

	private final TextArea description = new TextArea("Description");

	private final ComboBox<RequestCategory> category = new ComboBox<>("Category");

	private final TextField requestedBy = new TextField("Requested By");

	private final TextField department = new TextField("Department");

	private final NumberField quantity = new NumberField("Quantity");

	private final NumberField unitPrice = new NumberField("Unit Price");

	public RequestFormDialog(PurchaseRequestService service) {

		this.service = service;

		setHeaderTitle("Create Purchase Request");

		configureFields();

		configureBinder();

		Button saveButton = new Button("Submit Request", event -> saveRequest());

		Button cancelButton = new Button("Cancel", event -> close());

		saveButton.addThemeVariants(com.vaadin.flow.component.button.ButtonVariant.LUMO_PRIMARY);

		HorizontalLayout buttons = new HorizontalLayout(saveButton, cancelButton);

		VerticalLayout layout = new VerticalLayout(itemName, description, category, requestedBy, department, quantity,
				unitPrice, buttons);

		layout.setWidth("450px");

		add(layout);
	}

	private void configureFields() {

		category.setItems(RequestCategory.values());

		itemName.setRequiredIndicatorVisible(true);
		requestedBy.setRequiredIndicatorVisible(true);
		department.setRequiredIndicatorVisible(true);

		quantity.setMin(1);
		quantity.setStep(1);

		unitPrice.setMin(0.01);
		unitPrice.setStep(0.01);

		description.setMaxLength(1000);
	}

	private void configureBinder() {

		binder.forField(itemName).asRequired("Item name is required").bind(PurchaseRequest::getItemName,
				PurchaseRequest::setItemName);

		binder.forField(category).asRequired("Select a category").bind(PurchaseRequest::getCategory,
				PurchaseRequest::setCategory);

		binder.forField(requestedBy).asRequired("Employee name is required").bind(PurchaseRequest::getRequestedBy,
				PurchaseRequest::setRequestedBy);

		binder.forField(department).asRequired("Department is required").bind(PurchaseRequest::getDepartment,
				PurchaseRequest::setDepartment);

		binder.forField(description).bind(PurchaseRequest::getDescription, PurchaseRequest::setDescription);

		binder.forField(quantity).asRequired("Quantity is required")
				.withValidator(value -> value != null && value >= 1 && value == Math.floor(value),
						"Enter a positive whole number")
				.bind(request -> request.getQuantity() == null ? null : request.getQuantity().doubleValue(),
						(request, value) -> request.setQuantity(value == null ? null : value.intValue()));

		binder.forField(unitPrice).asRequired("Unit price is required")
				.withValidator(value -> value != null && value > 0, "Price must be greater than zero")
				.bind(request -> request.getUnitPrice() == null ? null : request.getUnitPrice().doubleValue(),
						(request, value) -> request.setUnitPrice(value == null ? null : BigDecimal.valueOf(value)));
	}

	private void saveRequest() {

		PurchaseRequest request = new PurchaseRequest();

		if (!binder.writeBeanIfValid(request)) {
			Notification.show("Please correct the validation errors");
			return;
		}

		try {

			service.createRequest(request);

			Notification.show("Purchase request submitted successfully!");

			close();

		} catch (Exception exception) {

			Notification.show("Unable to submit purchase request");
		}
	}

}
