package in.aushadhisetu.inventory;

import in.aushadhisetu.common.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class InventoryController {
    private final InventoryService inventoryService;
    private final CurrentUserService currentUser;
    public InventoryController(InventoryService inventoryService, CurrentUserService currentUser) {
        this.inventoryService = inventoryService; this.currentUser = currentUser;
    }
    @GetMapping("/api/catalog/availability")
    public List<InventoryDtos.InventoryResponse> search(@RequestParam(defaultValue = "") String q,
                                                         @RequestParam(defaultValue = "") String city) { return inventoryService.search(q, city); }
    @GetMapping("/api/inventory/mine")
    public List<InventoryDtos.InventoryResponse> mine(Authentication auth) { return inventoryService.listForOwner(currentUser.require(auth)); }
    @PostMapping("/api/inventory/batches")
    public InventoryDtos.InventoryResponse add(@Valid @RequestBody InventoryDtos.AddBatchRequest request, Authentication auth) {
        return inventoryService.addBatch(currentUser.require(auth), request);
    }
    @PatchMapping("/api/inventory/batches/{id}/adjust")
    public InventoryDtos.InventoryResponse adjust(@PathVariable String id, @Valid @RequestBody InventoryDtos.AdjustStockRequest request, Authentication auth) {
        return inventoryService.adjustStock(currentUser.require(auth), id, request);
    }
}
