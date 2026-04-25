package com.uruntakip.urun_takip.view;

import com.uruntakip.urun_takip.entity.Product;
import com.uruntakip.urun_takip.service.ProductService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.Route;

@Route("")
public class ProductView extends VerticalLayout {

    private final ProductService productService;

    private TextField nameField;
    private NumberField priceField;
    private NumberField stockField;
    private Button saveButton;
    private Button updateButton;
    private Button deleteButton;
    private Grid<Product> productGrid;

    private final Binder<Product> binder = new Binder<>(Product.class);
    private Product selectedProduct = null;

    public ProductView(ProductService productService) {
        this.productService = productService;

        setSizeFull();
        setPadding(true);
        setSpacing(true);
        setAlignItems(Alignment.CENTER);
        getStyle()
                .set("background", "linear-gradient(135deg, #e0f7fa, #e8f5e9)")
                .set("padding", "30px");

        H1 title = new H1("Ürün Takip Uygulaması");
        title.getStyle()
                .set("margin", "0")
                .set("color", "#1f2937")
                .set("font-size", "36px")
                .set("font-weight", "700");

        H3 subtitle = new H3("Ürün ekleyin ve mevcut kayıtları kolayca görüntüleyin");
        subtitle.getStyle()
                .set("margin-top", "5px")
                .set("margin-bottom", "20px")
                .set("color", "#4b5563")
                .set("font-weight", "400")
                .set("font-size", "18px");

        VerticalLayout headerLayout = new VerticalLayout(title, subtitle);
        headerLayout.setSpacing(false);
        headerLayout.setPadding(false);
        headerLayout.setAlignItems(Alignment.CENTER);

        nameField = new TextField("Ürün Adı");
        nameField.setPlaceholder("Örn: Laptop");
        nameField.setWidthFull();

        priceField = new NumberField("Fiyat");
        priceField.setPlaceholder("Örn: 25000");
        priceField.setWidthFull();

        stockField = new NumberField("Stok");
        stockField.setPlaceholder("Örn: 10");
        stockField.setWidthFull();

        saveButton = new Button("Kaydet");
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
        saveButton.setWidthFull();
        saveButton.getStyle()
                .set("margin-top", "10px")
                .set("height", "45px")
                .set("font-size", "16px")
                .set("border-radius", "10px")
                .set("font-weight", "600");

        updateButton = new Button("Güncelle");
        updateButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        updateButton.setVisible(false);
        updateButton.getStyle()
                .set("height", "45px")
                .set("font-size", "16px")
                .set("border-radius", "10px")
                .set("font-weight", "600")
                .set("background-color", "#f59e0b")
                .set("color", "white");

        deleteButton = new Button("Sil");
        deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);
        deleteButton.setVisible(false);
        deleteButton.getStyle()
                .set("height", "45px")
                .set("font-size", "16px")
                .set("border-radius", "10px")
                .set("font-weight", "600");

        // ── Binder setup ─────────────────────────────────────────────────────
        binder.forField(nameField)
                .withValidator(name -> name != null && !name.trim().isEmpty(),
                        "Ürün adı boş olamaz.")
                .bind(Product::getName, Product::setName);

        binder.forField(priceField)
                .withValidator(price -> price != null, "Fiyat boş olamaz.")
                .withValidator(price -> price >= 0, "Fiyat negatif olamaz.")
                .bind(
                        product -> product.getPrice(),
                        (product, value) -> product.setPrice(value)
                );

        binder.forField(stockField)
                .withValidator(stock -> stock != null, "Stok boş olamaz.")
                .withValidator(stock -> stock >= 0, "Stok negatif olamaz.")
                .withConverter(
                        value -> value == null ? null : value.intValue(),
                        value -> value == null ? null : value.doubleValue(),
                        "Geçerli bir stok değeri girin."
                )
                .bind(Product::getStock, Product::setStock);
        // ─────────────────────────────────────────────────────────────────────

        // ✅ FIX: buttons get width("50%") so they share the row evenly,
        //    and the HorizontalLayout itself is widthFull + no extra padding.
        updateButton.setWidth("50%");
        deleteButton.setWidth("50%");

        HorizontalLayout buttonLayout = new HorizontalLayout(updateButton, deleteButton);
        buttonLayout.setWidthFull();
        buttonLayout.setSpacing(true);
        buttonLayout.setPadding(false);        // ✅ no extra padding pushing them out
        buttonLayout.setMargin(false);
        buttonLayout.getStyle().set("margin-top", "10px");

        VerticalLayout formLayout = new VerticalLayout();
        formLayout.setWidth("380px");
        formLayout.setPadding(true);
        formLayout.setSpacing(true);
        formLayout.setAlignItems(Alignment.STRETCH);
        formLayout.getStyle()
                .set("background", "white")
                .set("border-radius", "18px")
                .set("box-shadow", "0 8px 24px rgba(0,0,0,0.12)")
                .set("padding", "25px");

        H3 formTitle = new H3("Yeni Ürün Ekle");
        formTitle.getStyle()
                .set("margin-top", "0")
                .set("margin-bottom", "10px")
                .set("color", "#111827");

        formLayout.add(formTitle, nameField, priceField, stockField, saveButton, buttonLayout);

        productGrid = new Grid<>(Product.class, false);
        productGrid.addColumn(Product::getId).setHeader("ID").setAutoWidth(true);
        productGrid.addColumn(Product::getName).setHeader("Ürün Adı").setAutoWidth(true).setFlexGrow(1);
        productGrid.addColumn(Product::getPrice).setHeader("Fiyat").setAutoWidth(true);
        productGrid.addColumn(Product::getStock).setHeader("Stok").setAutoWidth(true);

        productGrid.asSingleSelect().addValueChangeListener(event -> {
            selectedProduct = event.getValue();
            if (selectedProduct != null) {
                binder.readBean(selectedProduct);
                saveButton.setVisible(false);
                updateButton.setVisible(true);
                deleteButton.setVisible(true);
            } else {
                clearForm();
                saveButton.setVisible(true);
                updateButton.setVisible(false);
                deleteButton.setVisible(false);
            }
        });

        productGrid.setWidthFull();
        productGrid.setHeight("350px");
        productGrid.getStyle()
                .set("border-radius", "18px")
                .set("overflow", "hidden")
                .set("box-shadow", "0 8px 24px rgba(0,0,0,0.10)");

        VerticalLayout gridLayout = new VerticalLayout();
        gridLayout.setWidth("800px");
        gridLayout.setPadding(true);
        gridLayout.setSpacing(true);
        gridLayout.getStyle()
                .set("background", "white")
                .set("border-radius", "18px")
                .set("box-shadow", "0 8px 24px rgba(0,0,0,0.12)")
                .set("padding", "25px");

        H3 gridTitle = new H3("Kayıtlı Ürünler");
        gridTitle.getStyle()
                .set("margin-top", "0")
                .set("margin-bottom", "10px")
                .set("color", "#111827");

        gridLayout.add(gridTitle, productGrid);

        HorizontalLayout contentLayout = new HorizontalLayout(formLayout, gridLayout);
        contentLayout.setWidthFull();
        contentLayout.setSpacing(true);
        contentLayout.setJustifyContentMode(JustifyContentMode.CENTER);
        contentLayout.setAlignItems(Alignment.START);

        updateGrid();

        saveButton.addClickListener(event -> {
            Product product = new Product();
            try {
                binder.writeBean(product);
            } catch (ValidationException e) {
                Notification.show("Lütfen formdaki hataları düzeltin.", 3000, Position.MIDDLE);
                return;
            }
            productService.saveProduct(product);
            updateGrid();
            clearForm();
            Notification.show("Ürün başarıyla kaydedildi.", 3000, Position.MIDDLE);
        });

        updateButton.addClickListener(event -> {
            if (selectedProduct == null) {
                Notification.show("Lütfen güncellenecek bir ürün seçin.", 3000, Position.MIDDLE);
                return;
            }
            try {
                binder.writeBean(selectedProduct);
            } catch (ValidationException e) {
                Notification.show("Lütfen formdaki hataları düzeltin.", 3000, Position.MIDDLE);
                return;
            }
            productService.saveProduct(selectedProduct);
            productGrid.asSingleSelect().clear();
            updateGrid();
            clearForm();
            saveButton.setVisible(true);
            updateButton.setVisible(false);
            deleteButton.setVisible(false);
            Notification.show("Ürün başarıyla güncellendi.", 3000, Position.MIDDLE);
        });

        deleteButton.addClickListener(event -> {
            if (selectedProduct != null) {
                productService.deleteProduct(selectedProduct.getId());
                productGrid.asSingleSelect().clear();
                updateGrid();
                clearForm();
                saveButton.setVisible(true);
                updateButton.setVisible(false);
                deleteButton.setVisible(false);
                Notification.show("Ürün başarıyla silindi.", 3000, Position.MIDDLE);
            } else {
                Notification.show("Lütfen silinecek bir ürün seçin.", 3000, Position.MIDDLE);
            }
        });

        add(headerLayout, contentLayout);
    }

    private void updateGrid() {
        productGrid.setItems(productService.getAllProducts());
    }

    private void clearForm() {
        selectedProduct = null;
        binder.readBean(new Product());
    }
}