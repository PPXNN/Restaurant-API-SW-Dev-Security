package ku.restaurant.controller;

import jakarta.validation.Valid;
import ku.restaurant.dto.RestaurantRequest;
import ku.restaurant.entity.Restaurant;
import ku.restaurant.service.RestaurantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/*
    GET = Read
    POST = Create
    PUT = Update
    DELETE = Delete
*/
@RestController
@RequestMapping("/api")
public class RestaurantController {

    private static final int MAX_PAGE_SIZE = 100;
    private static final Set<String> SORTABLE_FIELDS =
            Set.of("name", "rating", "location", "createdAt");

    private RestaurantService service;

    @Autowired
    public RestaurantController(RestaurantService service) {
        this.service = service;
    }

    // Lab 6: Pagination
    @GetMapping("/restaurants")
    public Page<Restaurant> getAllRestaurants(
            @RequestParam(value = "offset", required = false) Integer offset,
            @RequestParam(value = "pageSize", required = false) Integer pageSize,
            @RequestParam(value = "sortBy", required = false) String sortBy) {

        if (null == offset || offset < 0) offset = 0;
        if (null == pageSize || pageSize < 1) pageSize = 10;
        // Do not let a client ask for everything at once
        pageSize = Math.min(pageSize, MAX_PAGE_SIZE);
        if (!StringUtils.hasText(sortBy)) sortBy = "name";
        // Only allow sorting by known fields (GlobalExceptionHandler -> 400)
        if (!SORTABLE_FIELDS.contains(sortBy))
            throw new IllegalArgumentException("Invalid sortBy: " + sortBy);

        return service.getRestaurantsPage(PageRequest.of(offset, pageSize, Sort.by(sortBy)));
    }

    @GetMapping("/restaurants/{id}")
    public Restaurant getRestaurantById(@PathVariable UUID id) {
        return service.getRestaurantById(id);
    }

    @GetMapping("/restaurants/name/{name}")
    public Restaurant getRestaurantByName(@PathVariable String name) {
        return service.getRestaurantByName(name);
    }

    @GetMapping("/restaurants/location/{location}")
    public List<Restaurant> getRestaurantByLocation(@PathVariable String location) {
        return service.getRestaurantByLocation(location);
    }

    @PostMapping("/restaurants")
    public Restaurant create(@Valid @RequestBody RestaurantRequest restaurant) {
        return service.create(restaurant);
    }

    @PutMapping("/restaurants")
    public Restaurant update(@Valid @RequestBody RestaurantRequest restaurant) {
        return service.update(restaurant);
    }

    @DeleteMapping("/restaurants/{id}")
    public Restaurant delete(@PathVariable UUID id) {
        return service.delete(id);
    }

    @GetMapping("/greeting")
    public String greeting() {
        return "Hello from API";
    }

    @GetMapping("/test")
    public String test() {
        return "test";
    }
}
