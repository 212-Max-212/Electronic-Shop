package org.example.ui.main_page;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.example.category.Category;
import org.example.category.CategoryDao;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

public class CategorySidebar {

    private final VBox list;
    private final Label rootTemplate;
    private final Label subTemplate;
    private final CategoryDao categoryDao;
    private final Consumer<Set<Long>> onSelect;

    public CategorySidebar(VBox list, Label rootTemplate, Label subTemplate,
                           CategoryDao categoryDao, Consumer<Set<Long>> onSelect) {
        this.list = list;
        this.rootTemplate = rootTemplate;
        this.subTemplate = subTemplate;
        this.categoryDao = categoryDao;
        this.onSelect = onSelect;
    }

    public void show() {
        render(null);
    }

    private void render(Category selectedRoot) {
        list.getChildren().clear();

        list.getChildren().add(rootLabel("All products", () -> {
            render(null);
            onSelect.accept(Set.of());
        }));

        for (Category root : categoryDao.findRootCategories()) {
            list.getChildren().add(rootLabel(root.name(), () -> selectRoot(root)));

            if (selectedRoot != null && root.id().equals(selectedRoot.id())) {
                for (Category sub : categoryDao.findByParentId(root.id()))
                    list.getChildren().add(subLabel(sub));
            }
        }
    }

    private void selectRoot(Category root) {
        Set<Long> ids = new HashSet<>();
        ids.add(root.id());
        categoryDao.findByParentId(root.id()).forEach(c -> ids.add(c.id()));

        render(root);
        onSelect.accept(ids);
    }

    private Label rootLabel(String name, Runnable action) {
        Label label = new Label(name);
        label.setFont(rootTemplate.getFont());
        label.setCursor(rootTemplate.getCursor());
        label.setOnMouseClicked(e -> action.run());
        return label;
    }

    private Label subLabel(Category sub) {
        Label label = new Label(sub.name());
        label.setFont(subTemplate.getFont());
        label.setPadding(subTemplate.getPadding());
        label.setCursor(subTemplate.getCursor());
        label.setOnMouseClicked(e -> onSelect.accept(Set.of(sub.id())));
        return label;
    }
}