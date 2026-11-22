package com.project.smart_wallet.repository;

import com.project.smart_wallet.domain.Asset;
import com.project.smart_wallet.domain.AssetType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface AssetRepository extends JpaRepository<Asset, Long> {

    boolean existsByNameAndSymbolAllIgnoringCase(String name, String symbol);

    List<Asset> findAllByAssetType(AssetType assetType);

    @Query("""
            SELECT a
            FROM Asset a
            WHERE
                :query IS NULL
                OR LOWER(a.name) LIKE CONCAT('%', LOWER(TRIM(:query)), '%')
                OR LOWER(a.symbol) LIKE CONCAT('%', LOWER(TRIM(:query)), '%')
    """)
    Page<Asset> searchByNameOrSymbol(Pageable pageable, String query);
}
