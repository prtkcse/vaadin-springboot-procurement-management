package enterprise.sharma.prateek.procureflow.view;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;

import enterprise.sharma.prateek.procureflow.entity.PurchaseRequest;
import enterprise.sharma.prateek.procureflow.entity.RequestStatus;
import enterprise.sharma.prateek.procureflow.service.PurchaseRequestService;

@Route("requests")
public class RequestListView extends VerticalLayout {

	private final PurchaseRequestService service;

	private final Grid<PurchaseRequest> grid = new Grid<>(PurchaseRequest.class, false);

	private final TextField searchField = new TextField();

	private final ComboBox<RequestStatus> statusFilter = new ComboBox<>();

	private List<PurchaseRequest> requests;

	public RequestListView(PurchaseRequestService service) {

		this.service = service;

		setSizeFull();
		setPadding(true);

		configureGrid();
		configureFilters();

		H2 heading = new H2("Purchase Requests");

		Button createButton = new Button("Create Request", event -> openCreateDialog());

		createButton.addThemeVariants(com.vaadin.flow.component.button.ButtonVariant.LUMO_PRIMARY);

		HorizontalLayout header = new HorizontalLayout(heading, createButton);

		header.setWidthFull();
		header.setAlignItems(Alignment.CENTER);
		header.expand(heading);

		HorizontalLayout filters = new HorizontalLayout(searchField, statusFilter);

		add(header, filters, grid);

		refreshGrid();
	}

	private void configureGrid() {

		grid.addColumn(PurchaseRequest::getId).setHeader("Request ID").setAutoWidth(true);

		grid.addColumn(PurchaseRequest::getItemName).setHeader("Item").setAutoWidth(true);

		grid.addColumn(PurchaseRequest::getRequestedBy).setHeader("Requested By").setAutoWidth(true);

		grid.addColumn(PurchaseRequest::getDepartment).setHeader("Department");

		grid.addColumn(request -> request.getTotalAmount()).setHeader("Total Amount").setAutoWidth(true);

		grid.addComponentColumn(request -> {

			Span status = new Span(request.getStatus().name());

			status.getElement().getThemeList().add("badge");

			switch (request.getStatus()) {

			case APPROVED -> status.getElement().getThemeList().add("success");

			case REJECTED -> status.getElement().getThemeList().add("error");

			default -> status.getElement().getThemeList().add("contrast");
			}

			return status;

		}).setHeader("Status");

		grid.addColumn(request -> request.getCreatedAt() == null ? ""
				: request.getCreatedAt().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy"))).setHeader("Created Date");

		grid.addComponentColumn(request -> {

			Button approve = new Button("Approve", event -> approveRequest(request));

			Button reject = new Button("Reject", event -> rejectRequest(request));

			approve.setEnabled(request.getStatus() == RequestStatus.PENDING);

			reject.setEnabled(request.getStatus() == RequestStatus.PENDING);

			return new HorizontalLayout(approve, reject);

		}).setHeader("Actions");
	}

	private void configureFilters() {

		searchField.setPlaceholder("Search by item or employee");
		searchField.setClearButtonVisible(true);

		statusFilter.setPlaceholder("Filter by status");
		statusFilter.setItems(RequestStatus.values());
		statusFilter.setClearButtonVisible(true);

		searchField.addValueChangeListener(event -> applyFilters());

		statusFilter.addValueChangeListener(event -> applyFilters());
	}

	private void refreshGrid() {

		requests = service.findAll();

		applyFilters();
	}

	private void applyFilters() {

		if (requests == null) {
			return;
		}

		String search = searchField.getValue() == null ? "" : searchField.getValue().toLowerCase(Locale.ROOT);

		RequestStatus selectedStatus = statusFilter.getValue();

		List<PurchaseRequest> filtered = requests.stream()
				.filter(request -> request.getItemName().toLowerCase(Locale.ROOT).contains(search)
						|| request.getRequestedBy().toLowerCase(Locale.ROOT).contains(search))
				.filter(request -> selectedStatus == null || request.getStatus() == selectedStatus)
				.collect(Collectors.toList());

		grid.setItems(filtered);
	}

	private void openCreateDialog() {

		RequestFormDialog dialog = new RequestFormDialog(service);

		dialog.addOpenedChangeListener(event -> {

			if (!event.isOpened()) {
				refreshGrid();
			}
		});

		dialog.open();
	}

	private void approveRequest(PurchaseRequest request) {

		service.approveRequest(request.getId(), "Demo Manager", "Approved");

		Notification.show("Request approved");

		refreshGrid();
	}

	private void rejectRequest(PurchaseRequest request) {

		Dialog dialog = new Dialog();

		dialog.setHeaderTitle("Reject Purchase Request");

		TextArea reason = new TextArea("Rejection Reason");

		reason.setRequired(true);
		reason.setWidthFull();

		Button rejectButton = new Button("Confirm Rejection", event -> {

			if (reason.getValue() == null || reason.getValue().isBlank()) {

				Notification.show("Please provide a rejection reason");

				return;
			}

			service.rejectRequest(request.getId(), "Demo Manager", reason.getValue());

			dialog.close();

			Notification.show("Request rejected");

			refreshGrid();
		});

		Button cancelButton = new Button("Cancel", event -> dialog.close());

		dialog.add(reason, new HorizontalLayout(rejectButton, cancelButton));

		dialog.open();
	}

}
