package com.whut.lostfound.service;

import com.whut.lostfound.dto.ClaimRequest;
import com.whut.lostfound.entity.Claim;
import com.whut.lostfound.entity.FoundItem;
import com.whut.lostfound.entity.LostItem;
import com.whut.lostfound.exception.BusinessException;
import com.whut.lostfound.mapper.ClaimMapper;
import com.whut.lostfound.mapper.FoundItemMapper;
import com.whut.lostfound.mapper.LostItemMapper;
import com.whut.lostfound.service.impl.ClaimServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 认领归还闭环单元测试：覆盖发起、鉴权、审核、归还状态流转。
 */
class ClaimServiceImplTest {

    private ClaimServiceImpl claimService;
    private ClaimMapper claimMapper;
    private LostItemMapper lostItemMapper;
    private FoundItemMapper foundItemMapper;

    @BeforeEach
    void setUp() {
        claimService = new ClaimServiceImpl();
        claimMapper = mock(ClaimMapper.class);
        lostItemMapper = mock(LostItemMapper.class);
        foundItemMapper = mock(FoundItemMapper.class);
        ReflectionTestUtils.setField(claimService, "claimMapper", claimMapper);
        ReflectionTestUtils.setField(claimService, "lostItemMapper", lostItemMapper);
        ReflectionTestUtils.setField(claimService, "foundItemMapper", foundItemMapper);
    }

    @Test
    void create_onFoundItem_setsOwnerAsPublisher() {
        FoundItem found = new FoundItem();
        found.setId(10L);
        found.setUserId(2L);
        found.setStatus(0);
        when(foundItemMapper.findById(10L)).thenReturn(found);

        ClaimRequest req = new ClaimRequest();
        req.setFoundItemId(10L);
        req.setMessage("这是我的");

        Claim claim = claimService.create(1L, req);

        assertEquals(1L, claim.getApplicantId());
        assertEquals(2L, claim.getOwnerId());
        verify(claimMapper).insert(any(Claim.class));
    }

    @Test
    void create_ownItem_throws() {
        FoundItem found = new FoundItem();
        found.setId(10L);
        found.setUserId(1L);
        when(foundItemMapper.findById(10L)).thenReturn(found);

        ClaimRequest req = new ClaimRequest();
        req.setFoundItemId(10L);

        assertThrows(BusinessException.class, () -> claimService.create(1L, req));
    }

    @Test
    void create_noTarget_throws() {
        ClaimRequest req = new ClaimRequest();
        assertThrows(BusinessException.class, () -> claimService.create(1L, req));
    }

    @Test
    void create_onLostItem_setsOwner() {
        LostItem lost = new LostItem();
        lost.setId(3L);
        lost.setUserId(5L);
        lost.setStatus(0);
        when(lostItemMapper.findById(3L)).thenReturn(lost);

        ClaimRequest req = new ClaimRequest();
        req.setLostItemId(3L);

        Claim claim = claimService.create(9L, req);
        assertEquals(5L, claim.getOwnerId());
    }

    @Test
    void review_byNonOwner_throws403() {
        Claim claim = pendingClaim();
        when(claimMapper.findById(1L)).thenReturn(claim);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> claimService.review(999L, 1L, true));
        assertEquals(403, ex.getCode());
    }

    @Test
    void review_approve_updatesStatusToApproved() {
        Claim claim = pendingClaim();
        when(claimMapper.findById(1L)).thenReturn(claim);

        claimService.review(2L, 1L, true);

        ArgumentCaptor<Integer> statusCap = ArgumentCaptor.forClass(Integer.class);
        verify(claimMapper).updateStatus(eq(1L), statusCap.capture());
        assertEquals(1, statusCap.getValue());
    }

    @Test
    void review_alreadyProcessed_throws() {
        Claim claim = pendingClaim();
        claim.setStatus(1);
        when(claimMapper.findById(1L)).thenReturn(claim);

        assertThrows(BusinessException.class, () -> claimService.review(2L, 1L, true));
    }

    @Test
    void confirmReturn_requiresApproved() {
        Claim claim = pendingClaim(); // status pending
        when(claimMapper.findById(1L)).thenReturn(claim);

        assertThrows(BusinessException.class, () -> claimService.confirmReturn(2L, 1L));
    }

    @Test
    void confirmReturn_marksClaimAndItemsReturned() {
        Claim claim = pendingClaim();
        claim.setStatus(1);
        claim.setLostItemId(20L);
        when(claimMapper.findById(1L)).thenReturn(claim);

        LostItem lost = new LostItem();
        lost.setId(20L);
        when(lostItemMapper.findById(20L)).thenReturn(lost);

        claimService.confirmReturn(2L, 1L);

        verify(claimMapper).updateStatus(1L, 3);
        ArgumentCaptor<LostItem> cap = ArgumentCaptor.forClass(LostItem.class);
        verify(lostItemMapper).update(cap.capture());
        assertEquals(1, cap.getValue().getStatus());
    }

    @Test
    void confirmReturn_marksBothLostAndFoundReturned() {
        Claim claim = pendingClaim();
        claim.setStatus(1);
        claim.setLostItemId(20L);
        claim.setFoundItemId(30L);
        when(claimMapper.findById(1L)).thenReturn(claim);

        LostItem lost = new LostItem();
        lost.setId(20L);
        when(lostItemMapper.findById(20L)).thenReturn(lost);
        FoundItem found = new FoundItem();
        found.setId(30L);
        when(foundItemMapper.findById(30L)).thenReturn(found);

        claimService.confirmReturn(2L, 1L);

        verify(claimMapper).updateStatus(1L, 3);
        ArgumentCaptor<LostItem> lostCap = ArgumentCaptor.forClass(LostItem.class);
        verify(lostItemMapper).update(lostCap.capture());
        assertEquals(1, lostCap.getValue().getStatus());
        ArgumentCaptor<FoundItem> foundCap = ArgumentCaptor.forClass(FoundItem.class);
        verify(foundItemMapper).update(foundCap.capture());
        assertEquals(1, foundCap.getValue().getStatus());
    }

    @Test
    void listByApplicant_nullUser_throws401() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> claimService.listByApplicant(null));
        assertEquals(401, ex.getCode());
    }

    private Claim pendingClaim() {
        Claim claim = new Claim();
        claim.setId(1L);
        claim.setApplicantId(1L);
        claim.setOwnerId(2L);
        claim.setStatus(0);
        return claim;
    }
}
