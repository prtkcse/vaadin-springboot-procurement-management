package enterprise.sharma.prateek.procureflow.view;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import enterprise.sharma.prateek.procureflow.service.PurchaseRequestService;

@Route("")
@PageTitle("ProcureFlow | Dashboard")
public class DashboardView extends VerticalLayout {

	private final PurchaseRequestService service;

	public DashboardView(PurchaseRequestService service) {

		this.service = service;

		setPadding(true);
		setSpacing(true);
		setSizeFull();

		H2 heading = new H2("Procurement Dashboard");

		HorizontalLayout statistics = new HorizontalLayout(
				createCard("Total Requests", String.valueOf(service.getTotalRequests())),
				createCard("Pending Approvals", String.valueOf(service.getPendingRequests())),
				createCard("Approved Requests", String.valueOf(service.getApprovedRequests())),
				createCard("Rejected Requests", String.valueOf(service.getRejectedRequests())));
		statistics.setWidthFull();

		BigDecimal expenditure = service.getApprovedExpenditure();

		NumberFormat currency = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

		H2 expenditureHeading = new H2("Approved Expenditure");

		H3 expenditureValue = new H3(currency.format(expenditure));

		expenditureValue.getStyle().set("color", "#16803c");

		VerticalLayout expenditureCard = new VerticalLayout(expenditureHeading, expenditureValue);

		expenditureCard.getStyle().set("background", "#f0fdf4").set("border-radius", "12px").set("padding", "20px");

		expenditureCard.setWidthFull();

		Button viewRequestsButton = new Button("View Requests",
				event -> UI.getCurrent().navigate(RequestListView.class));

		viewRequestsButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

		Button createRequestButton = new Button("Create Request", event -> openCreateRequestDialog());

		createRequestButton.addThemeVariants(ButtonVariant.LUMO_SUCCESS);

		HorizontalLayout actionButtons = new HorizontalLayout(viewRequestsButton, createRequestButton);

		actionButtons.setSpacing(true);

		add(heading, statistics, expenditureCard, actionButtons);
	}

	private VerticalLayout createCard(String title, String value) {

		H3 heading = new H3(title);

		Span number = new Span(value);

		number.getStyle().set("font-size", "28px").set("font-weight", "bold");

		VerticalLayout card = new VerticalLayout(heading, number);

		card.getStyle().set("background", "#f5f7fa").set("border-radius", "12px").set("padding", "20px")
				.set("min-width", "160px");

		return card;
	}

	private void openCreateRequestDialog() {

		RequestFormDialog dialog = new RequestFormDialog(service);

		dialog.addOpenedChangeListener(event -> {

			if (!event.isOpened()) {

				// Refresh dashboard data after dialog closes
				UI.getCurrent().getPage().reload();
			}
		});

		dialog.open();
	}

}
