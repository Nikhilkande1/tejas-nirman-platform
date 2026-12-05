package com.tejasnirman.calculation;

import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class UnitConversionService {
    public static final MathContext MC = new MathContext(16, RoundingMode.HALF_UP);

    public static final BigDecimal MM_PER_FOOT = new BigDecimal("304.8");
    public static final BigDecimal MM_PER_INCH = new BigDecimal("25.4");
    public static final BigDecimal MM_PER_CM = new BigDecimal("10");
    public static final BigDecimal MM_PER_METRE = new BigDecimal("1000");

    public static final BigDecimal SQFT_PER_SQM = new BigDecimal("10.7639104");
    public static final BigDecimal CFT_PER_CUM = new BigDecimal("35.3147");
    public static final BigDecimal CUM_PER_CFT = new BigDecimal("0.0283168");
    public static final BigDecimal LITRES_PER_CUM = new BigDecimal("1000");

    private static final Map<String, BigDecimal> LENGTH_TO_MM = Map.of(
            "MM", BigDecimal.ONE,
            "CM", MM_PER_CM,
            "M", MM_PER_METRE,
            "INCH", MM_PER_INCH,
            "IN", MM_PER_INCH,
            "FT", MM_PER_FOOT,
            "RFT", MM_PER_FOOT
    );

    private static final Map<String, BigDecimal> AREA_TO_SQM = Map.of(
            "SQMM", new BigDecimal("0.000001"),
            "SQM", BigDecimal.ONE,
            "SQFT", BigDecimal.ONE.divide(SQFT_PER_SQM, MC)
    );

    private static final Map<String, BigDecimal> VOLUME_TO_CUM = Map.of(
            "CUM", BigDecimal.ONE,
            "CFT", CUM_PER_CFT,
            "LITRE", BigDecimal.ONE.divide(LITRES_PER_CUM, MC),
            "L", BigDecimal.ONE.divide(LITRES_PER_CUM, MC)
    );

    private static final Set<String> SUPPORTED_FAMILIES = Set.of("LENGTH", "AREA", "VOLUME");

    public CalculationDtos.UnitConversionView convert(BigDecimal value, String fromUnitRaw, String toUnitRaw) {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Conversion value must be non-negative");
        }
        String from = normalizeUnit(fromUnitRaw);
        String to = normalizeUnit(toUnitRaw);

        if (LENGTH_TO_MM.containsKey(from) && LENGTH_TO_MM.containsKey(to)) {
            BigDecimal mm = toMillimetres(value, from);
            BigDecimal out = fromMillimetres(mm, to).setScale(4, RoundingMode.HALF_UP);
            return new CalculationDtos.UnitConversionView(value, from, out, to, "LENGTH");
        }
        if (AREA_TO_SQM.containsKey(from) && AREA_TO_SQM.containsKey(to)) {
            BigDecimal sqm = toSquareMetres(value, from);
            BigDecimal out = fromSquareMetres(sqm, to).setScale(4, RoundingMode.HALF_UP);
            return new CalculationDtos.UnitConversionView(value, from, out, to, "AREA");
        }
        if (VOLUME_TO_CUM.containsKey(from) && VOLUME_TO_CUM.containsKey(to)) {
            BigDecimal cum = toCubicMetres(value, from);
            BigDecimal out = fromCubicMetres(cum, to).setScale(4, RoundingMode.HALF_UP);
            return new CalculationDtos.UnitConversionView(value, from, out, to, "VOLUME");
        }
        throw new DomainException(
                ErrorCode.VALIDATION_FAILED,
                "Incompatible or unsupported conversion units: " + from + " -> " + to + " (supported families: " + SUPPORTED_FAMILIES + ")"
        );
    }

    public BigDecimal toMillimetres(BigDecimal value, String unitRaw) {
        String unit = normalizeUnit(unitRaw);
        BigDecimal factor = LENGTH_TO_MM.get(unit);
        if (factor == null) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Unsupported length unit: " + unitRaw);
        }
        return value.multiply(factor, MC);
    }

    public BigDecimal toMetres(BigDecimal value, String unitRaw) {
        return toMillimetres(value, unitRaw).divide(MM_PER_METRE, MC);
    }

    public BigDecimal fromMillimetres(BigDecimal mm, String toUnitRaw) {
        String unit = normalizeUnit(toUnitRaw);
        BigDecimal factor = LENGTH_TO_MM.get(unit);
        if (factor == null) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Unsupported length unit: " + toUnitRaw);
        }
        return mm.divide(factor, MC);
    }

    public BigDecimal toSquareMetres(BigDecimal value, String unitRaw) {
        String unit = normalizeUnit(unitRaw);
        BigDecimal factor = AREA_TO_SQM.get(unit);
        if (factor == null) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Unsupported area unit: " + unitRaw);
        }
        return value.multiply(factor, MC);
    }

    public BigDecimal fromSquareMetres(BigDecimal sqm, String toUnitRaw) {
        String unit = normalizeUnit(toUnitRaw);
        if ("SQFT".equals(unit)) {
            return sqm.multiply(SQFT_PER_SQM, MC);
        }
        BigDecimal factor = AREA_TO_SQM.get(unit);
        if (factor == null) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Unsupported area unit: " + toUnitRaw);
        }
        return sqm.divide(factor, MC);
    }

    public BigDecimal toCubicMetres(BigDecimal value, String unitRaw) {
        String unit = normalizeUnit(unitRaw);
        BigDecimal factor = VOLUME_TO_CUM.get(unit);
        if (factor == null) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Unsupported volume unit: " + unitRaw);
        }
        return value.multiply(factor, MC);
    }

    public BigDecimal fromCubicMetres(BigDecimal cum, String toUnitRaw) {
        String unit = normalizeUnit(toUnitRaw);
        if ("CFT".equals(unit)) {
            return cum.multiply(CFT_PER_CUM, MC);
        }
        BigDecimal factor = VOLUME_TO_CUM.get(unit);
        if (factor == null) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Unsupported volume unit: " + toUnitRaw);
        }
        return cum.divide(factor, MC);
    }

    private String normalizeUnit(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Unit code cannot be blank");
        }
        return raw.trim().toUpperCase(Locale.ROOT);
    }
}
