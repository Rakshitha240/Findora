package com.findora.datastructure;

import com.findora.domain.model.Category;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Manually implemented category hierarchy.
 *
 * <p>Mirrors the self-referencing {@code categories.parent_id} table and
 * supports subcategory-aware filtering without using {@code TreeMap}.</p>
 */
public final class CategoryTree {

    public static final int ROOT_ID = 0;

    private final TreeNode<Category> root;

    public CategoryTree() {
        this(new Category(ROOT_ID, "All Items", null));
    }

    public CategoryTree(Category rootCategory) {
        this.root = new TreeNode<>(Objects.requireNonNull(rootCategory, "rootCategory must not be null"));
    }

    public TreeNode<Category> getRoot() {
        return root;
    }

    /** Inserts a category below {@code parent}; rejects duplicate ids and cycles. */
    public TreeNode<Category> insert(TreeNode<Category> parent, Category category) {
        TreeNode<Category> parentNode = Objects.requireNonNull(parent, "parent must not be null");
        Category childCategory = Objects.requireNonNull(category, "category must not be null");

        if (findById(childCategory.getId()) != null) {
            throw new IllegalArgumentException("Duplicate category id: " + childCategory.getId());
        }
        TreeNode<Category> childNode = new TreeNode<>(childCategory);
        parentNode.addChild(childNode);
        return childNode;
    }

    public TreeNode<Category> findById(int id) {
        return find(node -> node.getValue().getId() == id);
    }

    public TreeNode<Category> findByName(String name) {
        Objects.requireNonNull(name, "name must not be null");
        return find(node -> node.getValue().getName().equalsIgnoreCase(name));
    }

    /**
     * Returns the id of the given category and all of its descendants.
     * Used so that filtering by "Electronics" also matches "Mobile" and "Laptop".
     */
    public List<Integer> descendantIdsOf(int id) {
        TreeNode<Category> node = findById(id);
        List<Integer> ids = new ArrayList<>();
        if (node != null) {
            collectIds(node, ids);
        }
        return ids;
    }

    /** Returns ids from the root down to the requested category, or an empty list. */
    public List<Integer> pathTo(int id) {
        List<Integer> path = new ArrayList<>();
        return buildPath(root, id, path) ? path : List.of();
    }

    public void traverseDFS(Consumer<TreeNode<Category>> visitor) {
        Objects.requireNonNull(visitor, "visitor must not be null");
        traverse(root, visitor);
    }

    public List<Category> toList() {
        List<Category> categories = new ArrayList<>();
        traverseDFS(node -> categories.add(node.getValue()));
        return categories;
    }

    public int size() {
        return root.countNodes();
    }

    /** Builds a tree from a flat list loaded from the database. */
    public static CategoryTree fromCategories(List<Category> categories) {
        Objects.requireNonNull(categories, "categories must not be null");

        Category rootCategory = null;
        for (Category category : categories) {
            if (category.getParentId() == null) {
                if (rootCategory != null) {
                    throw new IllegalArgumentException("More than one root category found.");
                }
                rootCategory = category;
            }
        }
        if (rootCategory == null) {
            throw new IllegalArgumentException("No root category found.");
        }

        CategoryTree tree = new CategoryTree(rootCategory);
        List<Category> remaining = new ArrayList<>(categories);
        remaining.remove(rootCategory);

        boolean progress = true;
        while (!remaining.isEmpty() && progress) {
            progress = false;
            Iterator<Category> iterator = remaining.iterator();
            while (iterator.hasNext()) {
                Category category = iterator.next();
                Integer parentId = category.getParentId();
                if (parentId == null) {
                    continue;
                }
                TreeNode<Category> parent = tree.findById(parentId);
                if (parent != null) {
                    tree.insert(parent, category);
                    iterator.remove();
                    progress = true;
                }
            }
        }

        if (!remaining.isEmpty()) {
            throw new IllegalArgumentException("Orphaned or cyclic categories: " + remaining);
        }
        return tree;
    }

    private TreeNode<Category> find(Predicate<TreeNode<Category>> predicate) {
        Objects.requireNonNull(predicate, "predicate must not be null");
        return findRecursive(root, predicate);
    }

    private TreeNode<Category> findRecursive(TreeNode<Category> node, Predicate<TreeNode<Category>> predicate) {
        if (predicate.test(node)) {
            return node;
        }
        for (TreeNode<Category> child : node.getChildren()) {
            TreeNode<Category> match = findRecursive(child, predicate);
            if (match != null) {
                return match;
            }
        }
        return null;
    }

    private void collectIds(TreeNode<Category> node, List<Integer> ids) {
        ids.add(node.getValue().getId());
        for (TreeNode<Category> child : node.getChildren()) {
            collectIds(child, ids);
        }
    }

    private boolean buildPath(TreeNode<Category> node, int id, List<Integer> path) {
        path.add(node.getValue().getId());
        if (node.getValue().getId() == id) {
            return true;
        }
        for (TreeNode<Category> child : node.getChildren()) {
            if (buildPath(child, id, path)) {
                return true;
            }
        }
        path.remove(path.size() - 1);
        return false;
    }

    private void traverse(TreeNode<Category> node, Consumer<TreeNode<Category>> visitor) {
        visitor.accept(node);
        for (TreeNode<Category> child : node.getChildren()) {
            traverse(child, visitor);
        }
    }

    @Override
    public String toString() {
        return root.toString();
    }
}
