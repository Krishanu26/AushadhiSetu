package in.aushadhisetu.reservation;

import in.aushadhisetu.common.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    private final ReservationService reservations;
    private final CurrentUserService currentUser;
    public ReservationController(ReservationService reservations, CurrentUserService currentUser) { this.reservations = reservations; this.currentUser = currentUser; }
    @PostMapping public ReservationDtos.ReservationResponse create(@Valid @RequestBody ReservationDtos.CreateRequest request, Authentication auth) {
        return reservations.create(currentUser.require(auth), request);
    }
    @GetMapping("/mine") public List<ReservationDtos.ReservationResponse> mine(Authentication auth) { return reservations.mine(currentUser.require(auth)); }
    @GetMapping("/pharmacy") public List<ReservationDtos.ReservationResponse> pharmacy(Authentication auth) { return reservations.forPharmacy(currentUser.require(auth)); }
    @PatchMapping("/{id}/status") public ReservationDtos.ReservationResponse update(@PathVariable String id,
            @Valid @RequestBody ReservationDtos.StatusRequest request, Authentication auth) {
        return reservations.updateStatus(currentUser.require(auth), id, request.status());
    }
}
