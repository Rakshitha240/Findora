package com.findora.service;

import com.findora.datastructure.Queue;
import com.findora.domain.entity.ClaimEntity;
import com.findora.domain.entity.ItemEntity;
import com.findora.domain.entity.UserEntity;
import com.findora.domain.enums.ClaimStatus;
import com.findora.domain.enums.ItemStatus;
import com.findora.domain.enums.ItemType;
import com.findora.dto.ClaimRequest;
import com.findora.dto.ClaimResponse;
import com.findora.dto.Mappers;
import com.findora.exception.ApiException;
import com.findora.repository.ClaimRepository;
import com.findora.repository.ItemRepository;
import com.findora.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ClaimService {

    /**
     * FIFO view of pending claim ids, implemented with the manual {@link Queue}.
     * PostgreSQL remains the source of truth; this is rebuilt on every admin read.
     */
    private final Queue<Long> pendingQueue = new Queue<>();

    private final ClaimRepository claimRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final ItemService itemService;

    public ClaimService(ClaimRepository claimRepository,
                        ItemRepository itemRepository,
                        UserRepository userRepository,
                        ItemService itemService) {
        this.claimRepository = claimRepository;
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
        this.itemService = itemService;
    }

    @Transactional
    public ClaimResponse submit(String username, ClaimRequest request) {
        UserEntity claimant = userRepository.findByUsername(username)
                .orElseThrow(() -> ApiException.unauthorized("Unknown user: " + username));

        ItemEntity foundItem = itemService.requireItem(request.foundItemId());
        if (foundItem.getItemType() != ItemType.FOUND) {
            throw ApiException.badRequest("Claims can only be submitted for found items");
        }
        if (foundItem.getStatus() == ItemStatus.RETURNED || foundItem.getStatus() == ItemStatus.ARCHIVED) {
            throw ApiException.badRequest("This item is no longer claimable");
        }
        if (claimRepository.existsByFoundItemIdAndClaimantIdAndStatus(
                foundItem.getId(), claimant.getId(), ClaimStatus.PENDING)) {
            throw ApiException.conflict("You already have a pending claim for this item");
        }
        if (request.lostItemId() != null) {
            ItemEntity lostItem = itemService.requireItem(request.lostItemId());
            if (lostItem.getItemType() != ItemType.LOST) {
                throw ApiException.badRequest("The linked report must be a lost item");
            }
        }

        ClaimEntity claim = new ClaimEntity();
        claim.setFoundItemId(foundItem.getId());
        claim.setLostItemId(request.lostItemId());
        claim.setClaimantId(claimant.getId());
        claim.setMessage(request.message());
        claim.setStatus(ClaimStatus.PENDING);
        claimRepository.save(claim);

        foundItem.setStatus(ItemStatus.PENDING_CLAIM);
        itemRepository.save(foundItem);

        synchronized (pendingQueue) {
            if (!pendingQueue.contains(claim.getId())) {
                pendingQueue.enqueue(claim.getId());
            }
        }
        return Mappers.toClaimResponse(claim, foundItem.getTitle(), claimant.getFullName());
    }

    public List<ClaimResponse> myClaims(String username) {
        UserEntity claimant = userRepository.findByUsername(username)
                .orElseThrow(() -> ApiException.unauthorized("Unknown user: " + username));
        return toResponses(claimRepository.findByClaimantIdOrderByCreatedAtDesc(claimant.getId()));
    }

    /** Returns pending claims in strict FIFO order and refreshes the manual queue. */
    public List<ClaimResponse> pendingClaims() {
        List<ClaimEntity> pending =
                claimRepository.findByStatusOrderByCreatedAtAscIdAsc(ClaimStatus.PENDING);
        synchronized (pendingQueue) {
            pendingQueue.clear();
            pending.forEach(claim -> pendingQueue.enqueue(claim.getId()));
        }
        return toResponses(pending);
    }

    public int pendingQueueSize() {
        synchronized (pendingQueue) {
            return pendingQueue.size();
        }
    }

    public ClaimResponse toResponse(ClaimEntity claim) {
        String foundTitle = itemRepository.findById(claim.getFoundItemId())
                .map(ItemEntity::getTitle)
                .orElse(null);
        String claimantName = userRepository.findById(claim.getClaimantId())
                .map(UserEntity::getFullName)
                .orElse(null);
        return Mappers.toClaimResponse(claim, foundTitle, claimantName);
    }

    public List<ClaimResponse> toResponses(List<ClaimEntity> claims) {
        Map<Long, String> itemTitles = new HashMap<>();
        itemRepository.findAll().forEach(item -> itemTitles.put(item.getId(), item.getTitle()));
        Map<Long, String> names = new HashMap<>();
        userRepository.findAll().forEach(user -> names.put(user.getId(), user.getFullName()));
        return claims.stream()
                .map(claim -> Mappers.toClaimResponse(claim,
                        itemTitles.get(claim.getFoundItemId()),
                        names.get(claim.getClaimantId())))
                .toList();
    }
}
