package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Controller
@RequiredArgsConstructor
public class IndexController {

    private static final Logger log = LoggerFactory.getLogger(IndexController.class);
    private final ApplianceService applianceService;
    private final MessageSource messageSource;

    @GetMapping("/")
    public String home(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            HttpSession session,
            Model model,
            Locale locale) {

        log.info("=== HOME PAGE REQUESTED ===");
        log.info("Search: {}, Category: {}, MinPrice: {}, MaxPrice: {}, Page: {}, Size: {}, SortBy: {}, SortDir: {}",
                search, category, minPrice, maxPrice, page, size, sortBy, sortDir);

        try {
            Sort sort = sortDir.equalsIgnoreCase("asc")
                    ? Sort.by(sortBy).ascending()
                    : Sort.by(sortBy).descending();

            Pageable pageable = PageRequest.of(page, size, sort);
            Page<Appliance> appliancePage;

            boolean hasSearch = search != null && !search.trim().isEmpty();
            boolean hasCategory = category != null && !category.trim().isEmpty();
            boolean hasMinPrice = minPrice != null;
            boolean hasMaxPrice = maxPrice != null;

            if (!hasMinPrice && hasMaxPrice) {
                minPrice = BigDecimal.ZERO;
                hasMinPrice = true;
                log.info("Setting minPrice to 0 because only maxPrice was provided");
            }

            if (hasMinPrice && !hasMaxPrice) {
                maxPrice = new BigDecimal("999999999");
                hasMaxPrice = true;
                log.info("Setting maxPrice to large number because only minPrice was provided");
            }

            if (hasMinPrice && hasMaxPrice && minPrice.compareTo(maxPrice) > 0) {
                BigDecimal temp = minPrice;
                minPrice = maxPrice;
                maxPrice = temp;
                log.info("Swapped minPrice and maxPrice because min > max");
            }

            if (hasSearch && hasCategory && hasMinPrice && hasMaxPrice) {
                log.info("Searching by name, category and price range (price >= {} AND <= {})", minPrice, maxPrice);
                appliancePage = applianceService.searchByNameAndCategoryAndPriceRange(
                        search, Category.valueOf(category), minPrice, maxPrice, pageable);
            } else if (hasSearch && hasCategory) {
                log.info("Searching by name and category");
                appliancePage = applianceService.searchByNameAndCategory(
                        search, Category.valueOf(category), pageable);
            } else if (hasSearch && hasMinPrice && hasMaxPrice) {
                log.info("Searching by name and price range (price >= {} AND <= {})", minPrice, maxPrice);
                appliancePage = applianceService.searchByNameAndPriceRange(
                        search, minPrice, maxPrice, pageable);
            } else if (hasCategory && hasMinPrice && hasMaxPrice) {
                log.info("Searching by category and price range (price >= {} AND <= {})", minPrice, maxPrice);
                appliancePage = applianceService.searchByCategoryAndPriceRange(
                        Category.valueOf(category), minPrice, maxPrice, pageable);
            } else if (hasSearch) {
                log.info("Searching by name: {}", search);
                appliancePage = applianceService.searchByName(search, pageable);
            } else if (hasCategory) {
                log.info("Filtering by category: {}", category);
                appliancePage = applianceService.searchByCategory(
                        Category.valueOf(category), pageable);
            } else if (hasMinPrice && hasMaxPrice) {
                log.info("Filtering by price range (price >= {} AND <= {})", minPrice, maxPrice);
                appliancePage = applianceService.searchByPriceRange(minPrice, maxPrice, pageable);
            } else {
                log.info("Showing all products with pagination");
                appliancePage = applianceService.findAllPaginated(pageable);
            }

            model.addAttribute("products", appliancePage.getContent());
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", appliancePage.getTotalPages());
            model.addAttribute("totalItems", appliancePage.getTotalElements());
            model.addAttribute("pageSize", size);
            model.addAttribute("search", search);
            model.addAttribute("category", category);
            model.addAttribute("minPrice", minPrice);
            model.addAttribute("maxPrice", maxPrice);
            model.addAttribute("sortBy", sortBy);
            model.addAttribute("sortDir", sortDir);
            model.addAttribute("categories", Category.values());

            int cartCount = getCartCount(session);
            model.addAttribute("cartCount", cartCount);

            List<SortOption> sortOptions = getSortOptions(sortBy, sortDir, search, category, minPrice, maxPrice, locale);
            model.addAttribute("sortOptions", sortOptions);

            log.info("Loaded {} appliances, page {}/{}",
                    appliancePage.getNumberOfElements(), page, appliancePage.getTotalPages());

        } catch (Exception e) {
            log.error("Error loading appliances: ", e);
            model.addAttribute("products", new ArrayList<>());
            model.addAttribute("error", "Помилка завантаження товарів: " + e.getMessage());
        }

        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "error/access-denied";
    }

    private int getCartCount(HttpSession session) {
        try {
            Object cart = session.getAttribute("cart");
            if (cart == null) return 0;
            if (cart instanceof java.util.Map) {
                return ((java.util.Map<?, ?>) cart).size();
            }
            return 0;
        } catch (Exception e) {
            return 0;
        }
    }

    private List<SortOption> getSortOptions(String currentSortBy, String currentSortDir,
                                            String search, String category,
                                            BigDecimal minPrice, BigDecimal maxPrice,
                                            Locale locale) {
        List<SortOption> options = new ArrayList<>();
        String baseUrl = buildBaseUrl(search, category, minPrice, maxPrice);

        String[][] sorts = {
                {"id", "asc", "sort.default"},
                {"name", "asc", "sort.name.asc"},
                {"name", "desc", "sort.name.desc"},
                {"price", "asc", "sort.price.asc"},
                {"price", "desc", "sort.price.desc"},
                {"power", "asc", "sort.power.asc"},
                {"power", "desc", "sort.power.desc"}
        };

        for (String[] sort : sorts) {
            String sortBy = sort[0];
            String sortDir = sort[1];
            String label = messageSource.getMessage(sort[2], null, locale);

            boolean selected = sortBy.equals(currentSortBy) && sortDir.equals(currentSortDir);
            String url = baseUrl + "&sortBy=" + sortBy + "&sortDir=" + sortDir;
            options.add(new SortOption(label, url, selected));
        }

        return options;
    }

    private String buildBaseUrl(String search, String category, BigDecimal minPrice, BigDecimal maxPrice) {
        StringBuilder url = new StringBuilder("/?");
        boolean hasParam = false;

        if (search != null && !search.trim().isEmpty()) {
            url.append("search=").append(search);
            hasParam = true;
        }
        if (category != null && !category.trim().isEmpty()) {
            if (hasParam) url.append("&");
            url.append("category=").append(category);
            hasParam = true;
        }
        if (minPrice != null) {
            if (hasParam) url.append("&");
            url.append("minPrice=").append(minPrice);
            hasParam = true;
        }
        if (maxPrice != null) {
            if (hasParam) url.append("&");
            url.append("maxPrice=").append(maxPrice);
            hasParam = true;
        }

        if (!hasParam) {
            return "/?";
        }

        return url.toString();
    }

    public static class SortOption {
        private final String label;
        private final String url;
        private final boolean selected;

        public SortOption(String label, String url, boolean selected) {
            this.label = label;
            this.url = url;
            this.selected = selected;
        }

        public String getLabel() { return label; }
        public String getUrl() { return url; }
        public boolean isSelected() { return selected; }
    }
}
