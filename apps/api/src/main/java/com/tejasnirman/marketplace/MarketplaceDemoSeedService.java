package com.tejasnirman.marketplace;

import com.tejasnirman.catalog.*;
import com.tejasnirman.finance.*;
import com.tejasnirman.identity.UserEntity;
import com.tejasnirman.identity.UserProfileEntity;
import com.tejasnirman.identity.UserProfileRepository;
import com.tejasnirman.identity.UserRepository;
import com.tejasnirman.organization.*;
import com.tejasnirman.supplier.SupplierProfileEntity;
import com.tejasnirman.supplier.SupplierProfileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Development / test / explicit seed utility.
 * Never active automatically in production unless explicitly enabled via 'dev', 'test', or 'seed' profile.
 */
@Service
@Profile({"dev", "test", "seed"})
public class MarketplaceDemoSeedService {
    private static final Logger log = LoggerFactory.getLogger(MarketplaceDemoSeedService.class);

    public static final UUID HYD_CITY_ID = UUID.fromString("11111111-1111-4111-8111-111111111001");
    public static final UUID BLR_CITY_ID = UUID.fromString("11111111-1111-4111-8111-111111111002");
    public static final UUID BUYER_ORG_ID = UUID.fromString("91000000-0000-4000-8000-000000000001");
    public static final UUID ULTRABUILD_SUPPLIER_PROFILE_ID = UUID.fromString("95000000-0000-4000-8000-000000000001");
    public static final UUID FIXTURES_SUPPLIER_PROFILE_ID = UUID.fromString("95000000-0000-4000-8000-000000000002");
    public static final UUID DEMO_FINANCE_ORG_ID = UUID.fromString("91000000-0000-4000-8000-000000000009");
    public static final UUID DEMO_FINANCE_USER_ID = UUID.fromString("90000000-0000-4000-8000-000000000009");
    public static final UUID ORG_OWNER_ROLE_ID = UUID.fromString("33333333-3333-4333-8333-333333330001");

    private final HomeDesignStyleRepository styleRepo;
    private final HomeDesignRepository designRepo;
    private final PropertyRepository propertyRepo;
    private final BusinessProfileRepository businessRepo;
    private final SupplierProfileRepository supplierProfileRepo;
    private final ProductRepository productRepo;
    private final ProductVariantRepository variantRepo;
    private final CategoryRepository categoryRepo;
    private final FinancePartnerRepository financePartnerRepo;
    private final FinanceProductRepository financeProductRepo;
    private final CustomerConsentRepository consentRepo;
    private final LoanEnquiryRepository loanEnquiryRepo;
    private final LoanEnquiryStatusHistoryRepository loanHistoryRepo;
    private final UserRepository userRepo;
    private final UserProfileRepository userProfileRepo;
    private final OrganizationRepository orgRepo;
    private final OrganizationMembershipRepository membershipRepo;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbc;

    public MarketplaceDemoSeedService(
            HomeDesignStyleRepository styleRepo,
            HomeDesignRepository designRepo,
            PropertyRepository propertyRepo,
            BusinessProfileRepository businessRepo,
            SupplierProfileRepository supplierProfileRepo,
            ProductRepository productRepo,
            ProductVariantRepository variantRepo,
            CategoryRepository categoryRepo,
            FinancePartnerRepository financePartnerRepo,
            FinanceProductRepository financeProductRepo,
            CustomerConsentRepository consentRepo,
            LoanEnquiryRepository loanEnquiryRepo,
            LoanEnquiryStatusHistoryRepository loanHistoryRepo,
            UserRepository userRepo,
            UserProfileRepository userProfileRepo,
            OrganizationRepository orgRepo,
            OrganizationMembershipRepository membershipRepo,
            PasswordEncoder passwordEncoder,
            JdbcTemplate jdbc
    ) {
        this.styleRepo = styleRepo;
        this.designRepo = designRepo;
        this.propertyRepo = propertyRepo;
        this.businessRepo = businessRepo;
        this.supplierProfileRepo = supplierProfileRepo;
        this.productRepo = productRepo;
        this.variantRepo = variantRepo;
        this.categoryRepo = categoryRepo;
        this.financePartnerRepo = financePartnerRepo;
        this.financeProductRepo = financeProductRepo;
        this.consentRepo = consentRepo;
        this.loanEnquiryRepo = loanEnquiryRepo;
        this.loanHistoryRepo = loanHistoryRepo;
        this.userRepo = userRepo;
        this.userProfileRepo = userProfileRepo;
        this.orgRepo = orgRepo;
        this.membershipRepo = membershipRepo;
        this.passwordEncoder = passwordEncoder;
        this.jdbc = jdbc;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seedDevelopmentDemoCatalog() {
        if (styleRepo.count() == 0) {
            seedStylesAndHomes();
        }
        if (propertyRepo.count() == 0) {
            seedProperties();
        }
        if (businessRepo.count() == 0) {
            seedBusinesses();
        }
        seedMaterialsCatalog();
        seedFinanceDemoEcosystem();
        seedProcurementAndProjectSamples();
        refreshSeededMediaUrls();
        log.info("Tejas Nirman development demo marketplace catalog verified ({} styles, {} designs, {} properties, {} businesses)",
                styleRepo.count(), designRepo.count(), propertyRepo.count(), businessRepo.count());
    }

    private void refreshSeededMediaUrls() {
        jdbc.update("UPDATE properties SET primary_image_url = ? WHERE slug IN ('gachibowli-plot-02', 'uppal-plot-07', 'miyapur-plot-12')", "/images/properties/hmda-corner-plot-aerial.jpg");
        jdbc.update("UPDATE properties SET primary_image_url = ? WHERE slug IN ('miyapur-apartment-04', 'gachibowli-apt-rent-09', 'kompally-apt-13')", "/images/properties/skyline-penthouse-terrace.jpg");
        jdbc.update("UPDATE properties SET primary_image_url = ? WHERE slug IN ('banjara-commercial-11', 'uppal-commercial-15')", "/images/commercial/boutique-commercial-bay.jpg");
        jdbc.update("UPDATE construction_service_offerings SET image_url = ? WHERE slug IN ('interior-design', 'renovation')", "/images/services/renovation-interiors-studio.jpg");
        jdbc.update("UPDATE construction_service_offerings SET image_url = ? WHERE slug IN ('structural-design', 'complete-home-construction')", "/images/construction/foundation-brickwork-site.jpg");
        jdbc.update("UPDATE construction_service_offerings SET image_url = ? WHERE slug = 'architecture-and-planning'", "/images/interiors/staircase-home-office.jpg");
        jdbc.update("UPDATE business_profiles SET image_url = ? WHERE business_category = 'INTERIOR_DESIGNER'", "/images/services/renovation-interiors-studio.jpg");
    }

    private void seedStylesAndHomes() {
        record StyleSeed(
                String slug, String name, String desc, String charsJson, String plot, int sqft,
                long minInr, long maxInr, String img, int floors, int beds, int baths, int sqYds,
                String designTitle, boolean has3d, String templateCode
        ) {}

        List<StyleSeed> styles = List.of(
                new StyleSeed("modern-contemporary", "Modern Contemporary Homes", "Clean cantilevered planes, warm limestone facades, and floor-to-ceiling glazing tuned for urban Indian plots.", "[\"Cantilevered roof slabs\",\"Full-height thermally broken glazing\",\"Warm stone & teak louvers\"]", "40x60 ft", 2850, 7200000, 12500000, "/images/hero/hero-luxury-residence.jpg", 2, 4, 4, 267, "The Kokapet Cantilever Residence", true, "MODERN_VILLA_4BHK"),
                new StyleSeed("luxury-villa", "Luxury Villa Homes", "Grand double-height foyers, private plunge decks, landscaped courts, and resort-grade finishes.", "[\"Double-height formal living\",\"Private plunge pool deck\",\"Imported stone cladding\"]", "50x80 ft", 4200, 13500000, 24000000, "/images/landscaping/courtyard-pool-solar.jpg", 2, 5, 5, 444, "Jubilee Reserve Luxury Villa", true, "LUXURY_VILLA_5BHK"),
                new StyleSeed("traditional-indian", "Traditional Indian Homes", "Mangalore clay roof tiles, carved teak pillars, jaali breeze screens, and ceremonial tulsi courtyards.", "[\"Mangalore clay tile pitched roof\",\"Carved timber thinnai verandah\",\"Cross-ventilated central courtyard\"]", "45x65 ft", 2950, 7500000, 13000000, "/images/homes/traditional-indian-courtyard.jpg", 2, 4, 4, 325, "Ananda Chowk Courtyard Home", true, "TRADITIONAL_COURTYARD"),
                new StyleSeed("south-indian", "South Indian Homes", "Granite plinths, athangudi-inspired verandas, deep eaves for monsoon shade, and Vastu orientation.", "[\"Shaded wrap-around sit-out\",\"Vastu-aligned Northeast entry\",\"Granite column colonnade\"]", "40x60 ft", 2650, 6800000, 11800000, "/images/homes/south-indian-contemporary-villa.jpg", 2, 4, 4, 267, "Dakshin Heritage G+1 Residence", true, "SOUTH_INDIAN_DUPLEX"),
                new StyleSeed("telangana-style", "Telangana-Style Homes", "Deccan plateau granite masonry, ventilated central verandas, shaded pergola decks, and cool terracotta tones.", "[\"Deccan stone thermal envelope\",\"Ventilated stairwell tower\",\"East-facing sit-out courtyard\"]", "35x55 ft", 2400, 6100000, 10200000, "/images/homes/south-indian-contemporary-villa.jpg", 2, 3, 3, 214, "Kakatiya Sandstone Residence", true, "TELANGANA_G1"),
                new StyleSeed("andhra-style", "Andhra-Style Homes", "Spacious manduva-inspired open courtyards, grand pooja alcove, cool lime-plaster finishes, and broad balconies.", "[\"Manduva central skylight\",\"Broad front pillared portico\",\"Double dining & pantry zones\"]", "40x60 ft", 2700, 6700000, 11400000, "/images/homes/traditional-indian-courtyard.jpg", 2, 4, 4, 267, "Godavari Manduva Duplex", true, "ANDHRA_MANDUVA"),
                new StyleSeed("minimalist", "Minimalist Homes", "Uncluttered volumes, crisp white stucco walls, warm oak accents, and calm daylight shafts.", "[\"Zero ornamentation facade\",\"Flush concealed doors\",\"Skylit staircase gallery\"]", "30x50 ft", 2100, 5400000, 8900000, "/images/homes/minimalist-glass-duplex.jpg", 2, 3, 3, 167, "Miyapur Zen Minimalist Villa", true, "MINIMALIST_3BHK"),
                new StyleSeed("modern-duplex", "Modern Duplex Homes", "Efficient G+1 twin-level planning maximizing private bedrooms upstairs and social entertaining below.", "[\"Double-height stairwell lounge\",\"Dual car porch & utility yard\",\"Upper family deck\"]", "30x60 ft", 2350, 6000000, 9800000, "/images/homes/minimalist-glass-duplex.jpg", 2, 3, 4, 200, "Narsingi Glass & Lime Duplex", true, "DUPLEX_3BHK"),
                new StyleSeed("independent-houses", "Independent Houses", "Practical freehold residences with setback perimeter gardens, rental-ready stair access, and rooftop water tanks.", "[\"Perimeter setback walkway\",\"Optional rooftop studio room\",\"Two-wheeler & SUV porch\"]", "30x40 ft", 1750, 4400000, 7400000, "/images/homes/south-indian-contemporary-villa.jpg", 2, 3, 3, 133, "Uppal Corner Independent House", false, null),
                new StyleSeed("modern-bungalows", "Modern Bungalows", "Sprawling single-level accessibility with wide sliding glass walls opening straight onto landscaped lawns.", "[\"Accessible single-floor layout\",\"Wrap-around garden deck\",\"High acoustic ceiling coffers\"]", "60x80 ft", 3100, 9200000, 15500000, "/images/homes/eco-tropical-bungalow.jpg", 1, 4, 4, 533, "Kompally Single-Level Bungalow", false, null),
                new StyleSeed("courtyard-homes", "Courtyard Homes", "Inward-looking sanctuaries built around an open rainwater courtyard ensuring privacy and natural cooling.", "[\"Internal landscaped atrium\",\"Rainwater harvesting lily pond\",\"Passive stack ventilation\"]", "40x65 ft", 2900, 7600000, 13200000, "/images/homes/traditional-indian-courtyard.jpg", 2, 4, 4, 289, "Patancheru Atrium Courtyard Villa", false, null),
                new StyleSeed("farmhouse-designs", "Farmhouse Designs", "Weekend countryside retreats featuring sweeping verandas, stone BBQ pergolas, and organic orchard lawns.", "[\"Wide timber deck verandas\",\"Outdoor firepit & kitchen pavilion\",\"Greywater orchard irrigation\"]", "80x120 ft", 3400, 8800000, 16000000, "/images/homes/eco-tropical-bungalow.jpg", 1, 3, 4, 1067, "Moinabad Orchard Farmhouse", false, null),
                new StyleSeed("mediterranean", "Mediterranean Homes", "Graceful terracotta arches, cream lime-washed walls, wrought-iron balconies, and sunlit tiled terraces.", "[\"Curved loggia archways\",\"Terracotta pergola terraces\",\"Cream mineral plaster finish\"]", "50x70 ft", 3550, 9800000, 17200000, "/images/properties/gated-community-villas.jpg", 2, 4, 5, 389, "Kokapet Terracotta Arch Villa", false, null),
                new StyleSeed("colonial-style", "Colonial-Style Homes", "Symmetrical facades, tall louvered wooden shutters, high ceilings, and classical front porticos.", "[\"Symmetrical columned porch\",\"Tall French louver windows\",\"Wrap-around upper balcony\"]", "45x70 ft", 3200, 8600000, 14800000, "/images/properties/gated-community-villas.jpg", 2, 4, 4, 350, "Secunderabad Verandah Manor", false, null),
                new StyleSeed("scandinavian", "Scandinavian Homes", "Warm pale birch palettes, steep snow-inspired pitched gables adapted for sun shading, and cozy minimalism.", "[\"Warm timber soffits & rafters\",\"High-daylight clerestory glass\",\"Neutral lime & oak interiors\"]", "35x55 ft", 2200, 5900000, 9500000, "/images/homes/minimalist-glass-duplex.jpg", 2, 3, 3, 214, "Nordic Light Duplex Concept", false, null),
                new StyleSeed("industrial-style", "Industrial-Style Homes", "Exposed fair-faced concrete beams, blackened mild-steel staircases, and lofty double-height studios.", "[\"Board-formed exposed RCC\",\"MS structural feature stair\",\"Loft-grade acoustics & glazing\"]", "35x55 ft", 2450, 6400000, 11000000, "/images/homes/industrial-loft-house.jpg", 2, 3, 3, 214, "Hitec Loft Industrial Home", false, null),
                new StyleSeed("tropical", "Tropical Homes", "Lush monsoon foliage integration, perforated breeze blocks, deep shaded overhangs, and bamboo screens.", "[\"Terracotta breeze-block jaali\",\"1200mm monsoon roof overhangs\",\"Semi-outdoor bath gardens\"]", "45x65 ft", 2800, 7400000, 12900000, "/images/homes/eco-tropical-bungalow.jpg", 2, 4, 4, 325, "Jubilee Tropical Monsoon Villa", false, null),
                new StyleSeed("eco-friendly", "Eco-Friendly Homes", "AAC thermal masonry, 5 kW rooftop solar arrays, solar water heaters, and net-zero water harvesting.", "[\"AAC low-embodied-carbon walls\",\"Grid-tied 5 kW solar pergola\",\"10,000L rainwater recharge sump\"]", "40x60 ft", 2500, 6600000, 10800000, "/images/landscaping/courtyard-pool-solar.jpg", 2, 4, 4, 267, "Deccan Solar Net-Zero Home", false, null),
                new StyleSeed("smart-homes", "Smart Homes", "Automated climate scenes, EV fast-charging bays, smart video locks, and fiber-ready utility shafts.", "[\"EV charger 7.4kW porch conduit\",\"KNX/Matter lighting busway\",\"Biometric video door station\"]", "40x60 ft", 3000, 8200000, 14500000, "/images/hero/hero-luxury-residence.jpg", 2, 4, 4, 267, "Cyberabad Connected Smart Villa", false, null),
                new StyleSeed("gated-community-villas", "Premium Gated Community Villas", "Cohesive masterplanned villa elevations with uniform setbacks, club views, and luxury double-car ports.", "[\"Masterplanned avenue elevation\",\"Private lift shaft provision\",\"Home office & staff quarters\"]", "45x75 ft", 3650, 11500000, 21000000, "/images/properties/gated-community-villas.jpg", 3, 4, 5, 375, "Neopolis Crest G+2 Villa", false, null)
        );

        OffsetDateTime now = OffsetDateTime.now();
        for (int i = 0; i < styles.size(); i++) {
            StyleSeed s = styles.get(i);
            UUID styleId = UUID.nameUUIDFromBytes(("tn-style-" + s.slug()).getBytes());
            HomeDesignStyleEntity st = new HomeDesignStyleEntity();
            st.setId(styleId);
            st.setSlug(s.slug());
            st.setName(s.name());
            st.setDescription(s.desc());
            st.setCharacteristicsJson(s.charsJson());
            st.setTypicalPlotDimensions(s.plot());
            st.setTypicalBuiltupAreaSqft(s.sqft());
            st.setIndicativeCostMinInr(BigDecimal.valueOf(s.minInr()));
            st.setIndicativeCostMaxInr(BigDecimal.valueOf(s.maxInr()));
            st.setHeroImageUrl(s.img());
            st.setSortOrder(i + 1);
            st.setDemo(true);
            st.setCreatedAt(now.minusDays(20 - i));
            styleRepo.save(st);

            HomeDesignEntity d = new HomeDesignEntity();
            d.setId(UUID.nameUUIDFromBytes(("tn-home-" + s.slug()).getBytes()));
            d.setStyleId(styleId);
            d.setSlug(s.slug() + "-concept");
            d.setTitle(s.designTitle());
            d.setSummary(s.desc() + " Configured with Vastu-friendly zoning, daylight cross-ventilation, and expandable BOQ schedules.");
            d.setArchitecturalStyle(s.name());
            d.setFloors(s.floors());
            d.setBedrooms(s.beds());
            d.setBathrooms(s.baths());
            d.setBuiltUpAreaSqft(s.sqft());
            d.setPlotDimensions(s.plot());
            d.setPlotAreaSqYds(s.sqYds());
            d.setParkingInfo(s.beds() >= 4 ? "2 Covered Car Bays + 2 EV Two-Wheeler Slots" : "1 Covered Car Porch + 2 Two-Wheelers");
            d.setGardenBalconyDetails("Front landscaped buffer, private master terrace balcony & shaded rear utility deck");
            d.setEstimatedCostMinInr(BigDecimal.valueOf(s.minInr()));
            d.setEstimatedCostMaxInr(BigDecimal.valueOf(s.maxInr()));
            d.setMaterialsOverview("Fe 550D TMT Steel, 200mm AAC Thermal Blocks, OPC 53 Concrete, uPVC Double Glazing & Vitrified Slab Flooring");
            d.setCustomizationOptionsJson("[\"Exterior cladding palette\",\"Kitchen island & utility orientation\",\"Rooftop solar pergola add-on\",\"Vastu entrance alignment\"]");
            d.setExteriorImageUrl(s.img());
            d.setInteriorImagesJson("[\"/images/interiors/luxury-living-kitchen.jpg\",\"/images/interiors/staircase-home-office.jpg\",\"/images/landscaping/courtyard-pool-solar.jpg\"]");
            d.setCityId(HYD_CITY_ID);
            d.setHasParametric3dTemplate(s.has3d());
            d.setParametricTemplateCode(s.templateCode());
            d.setDemo(true);
            d.setCreatedAt(now.minusHours(i));
            designRepo.save(d);
        }
    }

    private void seedProperties() {
        record PropSeed(String slug, String title, String mode, String type, String locality, long price, Long rent, int sqft, Integer sqYds, int beds, int baths, String facing, String img, String highlights) {}
        List<PropSeed> props = List.of(
                new PropSeed("kokapet-sky-villa-01", "Neopolis Crest 4BHK Courtyard Villa", "BUY", "VILLA", "Kokapet", 28500000L, null, 3450, 350, 4, 4, "East", "/images/properties/gated-community-villas.jpg", "HMDA approved corridor · Dual EV porch · Rooftop pergola deck"),
                new PropSeed("gachibowli-plot-02", "Gachibowli Financial District Corner Plot", "BUY", "PLOT", "Gachibowli", 19200000L, null, 3240, 360, 0, 0, "North-East", "/images/properties/hmda-corner-plot-aerial.jpg", "Clear title demo parcel · 40 ft BT avenue road · Ready for G+2 construction"),
                new PropSeed("narsingi-duplex-03", "Narsingi Limestone G+1 Independent Villa", "BUY", "INDEPENDENT_HOUSE", "Narsingi", 17400000L, null, 2650, 267, 4, 4, "East", "/images/homes/south-indian-contemporary-villa.jpg", "ORR Exit 18 access · Custom kitchen & Vastu plan · Demo sample"),
                new PropSeed("miyapur-apartment-04", "Miyapur Urban Meadows 3BHK Apartment", "BUY", "APARTMENT", "Miyapur", 9600000L, null, 1820, null, 3, 3, "East", "/images/properties/skyline-penthouse-terrace.jpg", "800m to Metro Station · IGBC Gold target community"),
                new PropSeed("kompally-bungalow-05", "Kompally Pine Grove 4BHK Bungalow", "BUY", "VILLA", "Kompally", 15800000L, null, 3100, 400, 4, 4, "North", "/images/landscaping/courtyard-pool-solar.jpg", "Solar roof + rainwater pond · Quiet cul-de-sac street"),
                new PropSeed("lbnagar-house-06", "LB Nagar Parkview 3BHK Independent Home", "BUY", "INDEPENDENT_HOUSE", "LB Nagar", 11200000L, null, 2050, 200, 3, 3, "East", "/images/homes/traditional-indian-courtyard.jpg", "Walkable to Metro · Separate ground rental unit provision"),
                new PropSeed("uppal-plot-07", "Uppal Industrial Corridor Residential Plot", "BUY", "PLOT", "Uppal", 8400000L, null, 2160, 240, 0, 0, "East", "/images/properties/hmda-corner-plot-aerial.jpg", "Gated layout roads · Municipal water line connection"),
                new PropSeed("kokapet-villa-rent-08", "Kokapet Furnished 4BHK Villa for Lease", "RENT", "VILLA", "Kokapet", 28500000L, 95000L, 3300, 320, 4, 4, "North", "/images/hero/hero-luxury-residence.jpg", "Modular teak kitchen · Solar backup · Pet friendly lawn"),
                new PropSeed("gachibowli-apt-rent-09", "Gachibowli Highline 3BHK Managed Flat", "RENT", "APARTMENT", "Gachibowli", 12500000L, 48000L, 1790, null, 3, 3, "West", "/images/properties/skyline-penthouse-terrace.jpg", "2 Covered parking slots · Clubhouse & co-working lounge"),
                new PropSeed("tellapur-villa-10", "Tellapur Greenway 4BHK Contemporary Home", "BUY", "VILLA", "Tellapur", 21500000L, null, 3050, 300, 4, 4, "East", "/images/hero/hero-luxury-residence.jpg", "Double-height dining courtyard · Ready for customization"),
                new PropSeed("banjara-commercial-11", "Road No 12 Studio & Office Floor", "RENT", "COMMERCIAL", "Banjara Hills", 42000000L, 165000L, 3800, null, 0, 4, "North", "/images/commercial/boutique-commercial-bay.jpg", "Grade-A glass facade · Dedicated 8-car basement parking"),
                new PropSeed("miyapur-plot-12", "Miyapur Lakeview HMDA Approved Plot", "BUY", "PLOT", "Miyapur", 9800000L, null, 2403, 267, 0, 0, "West", "/images/properties/hmda-corner-plot-aerial.jpg", "East-West ventilation belt · Avenue plantation complete"),
                new PropSeed("kompally-apt-13", "Kompally Courtyard 3BHK Corner Residence", "BUY", "APARTMENT", "Kompally", 8800000L, null, 1680, null, 3, 3, "East", "/images/properties/skyline-penthouse-terrace.jpg", "All-corner daylight apartment · Zero shared walls"),
                new PropSeed("narsingi-rent-14", "Narsingi Studio 2BHK Executive Rental", "RENT", "APARTMENT", "Narsingi", 7400000L, 32000L, 1280, null, 2, 2, "North", "/images/interiors/staircase-home-office.jpg", "Work-from-home desk corner · High-speed fiber ready"),
                new PropSeed("uppal-commercial-15", "Uppal Experience Showroom Retail Bay", "BUY", "COMMERCIAL", "Uppal", 24000000L, null, 2900, null, 0, 2, "East", "/images/commercial/boutique-commercial-bay.jpg", "Highway frontage for sanitaryware/tile showroom")
        );

        OffsetDateTime now = OffsetDateTime.now();
        for (int i = 0; i < props.size(); i++) {
            PropSeed p = props.get(i);
            PropertyEntity entity = new PropertyEntity();
            entity.setId(UUID.nameUUIDFromBytes(("tn-prop-" + p.slug()).getBytes()));
            entity.setSlug(p.slug());
            entity.setTitle(p.title());
            entity.setListingMode(p.mode());
            entity.setPropertyType(p.type());
            entity.setCityId(HYD_CITY_ID);
            entity.setLocality(p.locality());
            entity.setAddressSummary(p.locality() + ", Hyderabad Corridor, Telangana");
            entity.setPriceInr(BigDecimal.valueOf(p.price()));
            entity.setMonthlyRentInr(p.rent() != null ? BigDecimal.valueOf(p.rent()) : null);
            entity.setAreaSqft(p.sqft());
            entity.setPlotAreaSqYds(p.sqYds());
            entity.setBedrooms(p.beds());
            entity.setBathrooms(p.baths());
            entity.setFacing(p.facing());
            entity.setVerificationStatus("DEMO");
            entity.setPrimaryImageUrl(p.img());
            entity.setGalleryImagesJson("[\"" + p.img() + "\",\"/images/interiors/luxury-living-kitchen.jpg\"]");
            entity.setHighlights(p.highlights());
            entity.setListedByOrgId(BUYER_ORG_ID);
            entity.setDemo(true);
            entity.setCreatedAt(now.minusHours(i));
            propertyRepo.save(entity);
        }
    }

    private void seedBusinesses() {
        record BizSeed(String name, String category, String reg, String areas, String contact, String email, String phone, String spec, String img) {}
        List<BizSeed> list = List.of(
                // 10 Builders & Contractors
                new BizSeed("Deccan Skyline Infra Developers (DEMO)", "BUILDER", "36AAACD4821F1Z9", "Banjara Hills, Kokapet, Jubilee Hills", "Vikram Rao", "builder@deccanhomes.in", "9849011223", "Turnkey luxury G+1 to G+4 villas with live BOQ tracking", "/images/hero/hero-luxury-residence.jpg"),
                new BizSeed("Kakatiya Civil Works Pvt Ltd (DEMO)", "BUILDER", "36AAACK1122B1Z4", "Miyapur, Kukatpally, Narsingi", "Suresh Reddy", "info@kakatiyacivil.demo", "9849011002", "Villa foundations, RCC framing & finishing turnkey execution", "/images/construction/rcc-steel-site.jpg"),
                new BizSeed("Telangana Horizon Builders (DEMO)", "BUILDER", "36AAATH4421C1Z8", "Kompally, Medchal, Shamirpet", "Praveen Goud", "projects@horizonbuilders.demo", "9849011003", "Single-level modern bungalows & farmhouse communities", "/images/homes/eco-tropical-bungalow.jpg"),
                new BizSeed("Manjeera Turnkey Homes (DEMO)", "CONTRACTOR", "36AABFM5510D1Z1", "Gachibowli, Tellapur, Kollur", "Harish Varma", "desk@manjeerahomes.demo", "9849011004", "IS-456 RCC shell, plastering & brickwork contracts", "/images/construction/rcc-steel-site.jpg"),
                new BizSeed("Nava Deccan Structural Contractors (DEMO)", "CONTRACTOR", "36AAACN8831E1Z7", "LB Nagar, Uppal, Nagole", "Karthik Naidu", "contracts@navadeccan.demo", "9849011005", "Duplex & independent home civil packages", "/images/homes/south-indian-contemporary-villa.jpg"),
                new BizSeed("Secunderabad Heritage Constructions (DEMO)", "BUILDER", "36AAACS6621F1Z2", "Secunderabad, Bowenpally, Sainikpuri", "Anil Kumar", "build@secunderabadherit.demo", "9849011006", "Colonial & South Indian courtyard home builders", "/images/homes/traditional-indian-courtyard.jpg"),
                new BizSeed("Cyberabad GreenBuild Contractors (DEMO)", "CONTRACTOR", "36AAACG7731G1Z5", "Madhapur, Kondapur, Manikonda", "Deepak Nair", "contact@greenbuild.demo", "9849011007", "AAC thermal block masonry & solar-ready RCC frames", "/images/landscaping/courtyard-pool-solar.jpg"),
                new BizSeed("Charminar Stone & Concrete Works (DEMO)", "CONTRACTOR", "36AABFC1190H1Z3", "Shamshabad, Rajendranagar, Moinabad", "Imran Ali", "work@charminarstone.demo", "9849011008", "Stone plinths, compound walls & farmhouse pavilions", "/images/homes/eco-tropical-bungalow.jpg"),
                new BizSeed("Vamsi Residential Turnkey (DEMO)", "BUILDER", "36AAACV9901J1Z9", "Patancheru, Beeramguda, Ameenpur", "Vamsi Krishna", "build@vamsiturnkey.demo", "9849011009", "Budget-controlled 3BHK duplex construction", "/images/homes/minimalist-glass-duplex.jpg"),
                new BizSeed("Jubilee Boutique Developers (DEMO)", "PROPERTY_DEVELOPER", "36AAACJ2201K1Z6", "Jubilee Hills, Film Nagar, Kokapet", "Meenakshi Rao", "sales@jubileedev.demo", "9849011010", "Gated villa developments & custom plots", "/images/properties/gated-community-villas.jpg"),

                // 10 Suppliers, Dealers & Manufacturers
                new BizSeed("Telangana UltraBuild Supplies (DEMO)", "MATERIAL_DEALER", "36AAACT7712H1Z3", "Patancheru, Gachibowli, Kokapet", "Ramesh Naidu", "sales@telanganacements.in", "9849022334", "OPC 53 Cement, Fe 550D TMT Steel, AAC Blocks & Ready Mix", "/images/materials/materials-depot-showcase.jpg"),
                new BizSeed("Deccan Architectural Fixtures LLP (DEMO)", "MATERIAL_DEALER", "36AABFD3391K1Z8", "Uppal, LB Nagar, Banjara Hills", "Meera Deshpande", "sales@deccanfixtures.in", "9849033445", "Teak doors, uPVC windows, CP sanitaryware & switchgear", "/images/materials/materials-depot-showcase.jpg"),
                new BizSeed("Deccan Coromandel RMC & Cement (DEMO)", "MANUFACTURER", "36AAACD5512L1Z1", "Greater Hyderabad ORR", "Srinivas Rao", "dispatch@coromandelrmc.demo", "9849022003", "M25/M30 Ready Mix Concrete & 50kg OPC/PPC cement bags", "/images/materials/materials-depot-showcase.jpg"),
                new BizSeed("Bhagyanagar TMT & Structural Steel (DEMO)", "DISTRIBUTOR", "36AAACB7732M1Z8", "Jeedimetla, Patancheru, Uppal", "Rajesh Agarwal", "orders@bhagyanagarsteel.demo", "9849022004", "BIS Fe 550D TMT rebars, MS angles & binding wire", "/images/materials/materials-depot-showcase.jpg"),
                new BizSeed("Kaveri Tiles & Granite Yard (DEMO)", "MATERIAL_DEALER", "36AAACK9182M1Z2", "Sanath Nagar, Kukatpally, Jubilee Hills", "Prakash Reddy", "kyc@kaveritiles.in", "9849044556", "Full-body vitrified slabs, Tandur stone & bathroom ceramics", "/images/materials/materials-depot-showcase.jpg"),
                new BizSeed("Godavari AAC Green Blocks Mfg (DEMO)", "MANUFACTURER", "36AAACG3341N1Z4", "Shadnagar, Shamshabad, Hyderabad", "Mahesh Babu", "plant@godavariaac.demo", "9849022006", "Autoclaved aerated lightweight blocks & jointing mortar", "/images/materials/materials-depot-showcase.jpg"),
                new BizSeed("Surya River M-Sand & Aggregates (DEMO)", "DISTRIBUTOR", "36AAACS8811P1Z2", "Ghatkesar, Uppal, Medchal", "Kiran Kumar", "fleet@suryasand.demo", "9849022007", "Washed robo-sand, 20mm & 12mm graded granite aggregate", "/images/materials/materials-depot-showcase.jpg"),
                new BizSeed("Nizamabad Timber & Flush Doors (DEMO)", "MANUFACTURER", "36AAACN1123Q1Z7", "Katedan, Attapur, Madhapur", "Venkat Reddy", "mill@nizamabadtimber.demo", "9849022008", "Seasoned Burma teak frames, flush doors & digital locks", "/images/materials/materials-depot-showcase.jpg"),
                new BizSeed("Deccan Chroma Paints & Primers (DEMO)", "MATERIAL_DEALER", "36AAACD9988R1Z5", "Ameerpet, Somajiguda, Kondapur", "Lakshmi Devi", "supply@deccanchroma.demo", "9849022009", "Low-VOC interior emulsions, exterior elastomeric & PU waterproofing", "/images/materials/materials-depot-showcase.jpg"),
                new BizSeed("VoltGrid Electrical & Plumbing Depot (DEMO)", "DISTRIBUTOR", "36AAACV4411S1Z9", "Ranigunj, Secunderabad, Gachibowli", "Ashok Gupta", "trade@voltgrid.demo", "9849022010", "FRLS copper wiring, MCB boards, CPVC/Astral pipework", "/images/materials/materials-depot-showcase.jpg"),

                // 5 Architects & Interior Designers
                new BizSeed("Studio Nava Vastu & Architecture (DEMO)", "ARCHITECT", "COA/2018/99102", "Jubilee Hills, Kokapet, Bengaluru", "Ar. Nandini Verma", "studio@navavastu.demo", "9849033001", "Parametric 3D residences, Vastu courtyard villas & green homes", "/images/hero/hero-luxury-residence.jpg"),
                new BizSeed("Kala Deccan Architects (DEMO)", "ARCHITECT", "COA/2015/71204", "Banjara Hills, Narsingi, Tellapur", "Ar. Siddharth Rao", "hello@kaladeccan.demo", "9849033002", "Minimalist concrete residences & South Indian duplex planning", "/images/homes/minimalist-glass-duplex.jpg"),
                new BizSeed("Ananta Heritage Spatial Studio (DEMO)", "ARCHITECT", "COA/2019/10422", "Secunderabad, Kompally, Moinabad", "Ar. Kavya Menon", "design@anantastudio.demo", "9849033003", "Traditional courtyard architecture & adaptive heritage homes", "/images/homes/traditional-indian-courtyard.jpg"),
                new BizSeed("Ivory & Teak Interior Collective (DEMO)", "INTERIOR_DESIGNER", "IIID-HYD-4412", "Gachibowli, Kokapet, Madhapur", "Rhea Kapoor", "interiors@ivoryteak.demo", "9849033004", "Turnkey modular kitchens, teak millwork & acoustic ceilings", "/images/interiors/luxury-living-kitchen.jpg"),
                new BizSeed("Telangana Structural Engineers LLP (DEMO)", "STRUCTURAL_ENGINEER", "IEI-TG-8821", "Madhapur, Financial District", "Er. Raghu Prasad", "struct@telanganase.demo", "9849033005", "Post-tensioned slabs, seismic RCC & geo-tech peer reviews", "/images/construction/rcc-steel-site.jpg"),

                // 5 Construction Service Specialists
                new BizSeed("SunCrest Solar Rooftops & Pergolas (DEMO)", "CONSTRUCTION_SERVICE", "TG-SOLAR-331", "Hyderabad & Secunderabad", "Nikhil Varma", "solar@suncrest.demo", "9849044001", "Net-metered 3kW–15kW residential bifacial solar canopies", "/images/landscaping/courtyard-pool-solar.jpg"),
                new BizSeed("AquaShield Terrace Waterproofing (DEMO)", "CONSTRUCTION_SERVICE", "36AAACA6612T1Z2", "All Hyderabad Zones", "Prasad Babu", "care@aquashield.demo", "9849044002", "Crystalline terrace coating, basement injection & sump sealing", "/images/construction/rcc-steel-site.jpg"),
                new BizSeed("Verda Courtyard Landscaping Co. (DEMO)", "CONSTRUCTION_SERVICE", "36AAACV8821U1Z6", "Kokapet, Jubilee Hills, Moinabad", "Divya Sree", "garden@verda.demo", "9849044003", "Native trees, plunge pool decks, drip lawns & pergola stone", "/images/landscaping/courtyard-pool-solar.jpg"),
                new BizSeed("SparkWire MEP Electrical & Automation (DEMO)", "CONSTRUCTION_SERVICE", "CEIG-TG-9921", "Gachibowli, Kondapur, Miyapur", "Santosh Kumar", "mep@sparkwire.demo", "9849044004", "Smart switchboards, EV wallboxes & concealed lighting", "/images/interiors/luxury-living-kitchen.jpg"),
                new BizSeed("RenewCraft Home Renovation Experts (DEMO)", "CONSTRUCTION_SERVICE", "36AAACR1209V1Z1", "Banjara Hills, Begumpet, Sainikpuri", "Tarun Singh", "upgrade@renewcraft.demo", "9849044005", "Structural home extensions, bathroom & kitchen remodeling", "/images/homes/south-indian-contemporary-villa.jpg")
        );

        OffsetDateTime now = OffsetDateTime.now();
        for (int i = 0; i < list.size(); i++) {
            BizSeed b = list.get(i);
            BusinessProfileEntity bp = new BusinessProfileEntity();
            bp.setId(UUID.nameUUIDFromBytes(("tn-biz-" + i + "-" + b.email()).getBytes()));
            bp.setBusinessName(b.name());
            bp.setSlug("demo-biz-" + (i + 1));
            bp.setBusinessCategory(b.category());
            bp.setRegistrationNumber(b.reg());
            bp.setCityId(HYD_CITY_ID);
            bp.setServiceAreasText(b.areas());
            bp.setAddressLine1("Hyderabad Pilot Zone, Plot " + (10 + i));
            bp.setPincode("500034");
            bp.setContactName(b.contact());
            bp.setContactEmail(b.email());
            bp.setContactPhone(b.phone());
            bp.setSpecialties(b.spec());
            bp.setPortfolioSummary("Demonstrated sample profile for marketplace showcase.");
            bp.setImageUrl(b.img());
            bp.setVerificationStatus("APPROVED");
            bp.setDemo(true);
            bp.setCreatedAt(now.minusHours(i));
            bp.setUpdatedAt(now.minusHours(i));
            businessRepo.save(bp);
        }
    }

    private void seedMaterialsCatalog() {
        SupplierProfileEntity ultra = supplierProfileRepo.findById(ULTRABUILD_SUPPLIER_PROFILE_ID).orElse(null);
        SupplierProfileEntity fixtures = supplierProfileRepo.findById(FIXTURES_SUPPLIER_PROFILE_ID).orElse(null);
        if (ultra == null || fixtures == null) {
            return;
        }
        // Only add the expanded 30-product showcase if < 20 published products exist
        if (productRepo.count() >= 25) {
            return;
        }

        record ProdSeed(String sku, String name, String catSlug, String uom, double gst, double price, double moq, int lead, boolean isFixture, String img) {}
        List<ProdSeed> items = List.of(
                new ProdSeed("DM-CEM-OPC53", "UltraGrade OPC 53 Structural Cement (DEMO)", "cement-concrete", "BAG", 28.0, 395.0, 50, 1, false, "/images/materials/materials-depot-showcase.jpg"),
                new ProdSeed("DM-CEM-PPC", "EcoSlag PPC Plastering Cement (DEMO)", "cement-concrete", "BAG", 28.0, 368.0, 50, 1, false, "/images/materials/materials-depot-showcase.jpg"),
                new ProdSeed("DM-RMC-M25", "Ready-Mix Concrete M25 Grade Pumpable (DEMO)", "cement-concrete", "CUM", 18.0, 5150.0, 6, 1, false, "/images/construction/rcc-steel-site.jpg"),
                new ProdSeed("DM-STL-12MM", "Fe 550D Seismic TMT Rebar 12mm (DEMO)", "tmt-steel", "TON", 18.0, 63400.0, 2, 2, false, "/images/materials/materials-depot-showcase.jpg"),
                new ProdSeed("DM-STL-16MM", "Fe 550D Column TMT Rebar 16mm (DEMO)", "tmt-steel", "TON", 18.0, 63900.0, 2, 2, false, "/images/construction/rcc-steel-site.jpg"),
                new ProdSeed("DM-STL-BIND", "Annealed 18G Binding Wire Coil (DEMO)", "tmt-steel", "KG", 18.0, 82.0, 100, 1, false, "/images/materials/materials-depot-showcase.jpg"),
                new ProdSeed("DM-BLK-AAC200", "Thermal Acoustic AAC Block 600x200x200mm (DEMO)", "masonry-blocks", "CUM", 12.0, 4120.0, 10, 2, false, "/images/materials/materials-depot-showcase.jpg"),
                new ProdSeed("DM-BLK-AAC100", "Partition AAC Block 600x200x100mm (DEMO)", "masonry-blocks", "CUM", 12.0, 4050.0, 10, 2, false, "/images/materials/materials-depot-showcase.jpg"),
                new ProdSeed("DM-BRK-CLAY", "Kiln-Fired Red Clay Wire-Cut Bricks (DEMO)", "masonry-blocks", "UNIT", 12.0, 11.5, 2000, 3, false, "/images/materials/materials-depot-showcase.jpg"),
                new ProdSeed("DM-AGG-MSAND", "Double-Washed Concrete M-Sand (DEMO)", "aggregates-sand", "TON", 5.0, 1280.0, 20, 1, false, "/images/materials/materials-depot-showcase.jpg"),
                new ProdSeed("DM-AGG-20MM", "20mm Crushed Granite Structural Aggregate (DEMO)", "aggregates-sand", "TON", 5.0, 1120.0, 20, 1, false, "/images/materials/materials-depot-showcase.jpg"),
                new ProdSeed("DM-AGG-PLAST", "Fine Zone-II Plastering Robo-Sand (DEMO)", "aggregates-sand", "TON", 5.0, 1340.0, 15, 1, false, "/images/materials/materials-depot-showcase.jpg"),
                new ProdSeed("DM-TIL-GVT800", "Glazed Vitrified Ivory Slab 800x1600mm (DEMO)", "tiles-flooring", "SQFT", 18.0, 96.0, 250, 3, true, "/images/interiors/luxury-living-kitchen.jpg"),
                new ProdSeed("DM-TIL-PARKING", "Heavy-Duty Exterior Paver Tile 12mm (DEMO)", "tiles-flooring", "SQFT", 18.0, 68.0, 300, 3, true, "/images/landscaping/courtyard-pool-solar.jpg"),
                new ProdSeed("DM-FLR-TANDUR", "Honed Tandur Natural Grey Stone (DEMO)", "flooring-wood", "SQFT", 12.0, 64.0, 400, 3, true, "/images/homes/south-indian-contemporary-villa.jpg"),
                new ProdSeed("DM-FLR-OAK", "AC4 Engineered Oak Laminate Flooring (DEMO)", "flooring-wood", "SQFT", 18.0, 148.0, 200, 4, true, "/images/interiors/luxury-living-kitchen.jpg"),
                new ProdSeed("DM-PNT-EXT20L", "Elastomeric Weatherproof Exterior Emulsion 20L (DEMO)", "paints-finishes", "UNIT", 18.0, 5650.0, 4, 2, false, "/images/materials/materials-depot-showcase.jpg"),
                new ProdSeed("DM-PNT-INT20L", "Low-VOC Ivory Silk Interior Emulsion 20L (DEMO)", "paints-finishes", "UNIT", 18.0, 4850.0, 5, 2, false, "/images/materials/materials-depot-showcase.jpg"),
                new ProdSeed("DM-WP-TERRACE", "Acrylic Elastomeric Roof Waterproof Coat 20L (DEMO)", "paints-finishes", "UNIT", 18.0, 4490.0, 4, 2, false, "/images/landscaping/courtyard-pool-solar.jpg"),
                new ProdSeed("DM-ELC-25MM", "FRLS 2.5 sq mm Copper House Wire 90m (DEMO)", "electrical-conduits", "UNIT", 18.0, 2380.0, 10, 2, true, "/images/materials/materials-depot-showcase.jpg"),
                new ProdSeed("DM-ELC-DB12", "12-Way TPN Modular Distribution Board (DEMO)", "electrical-conduits", "UNIT", 18.0, 3950.0, 2, 2, true, "/images/materials/materials-depot-showcase.jpg"),
                new ProdSeed("DM-PLB-CPVC25", "SDR 11 CPVC Hot & Cold Pipe 25mm 3m (DEMO)", "plumbing-sanitary", "UNIT", 18.0, 445.0, 40, 2, true, "/images/materials/materials-depot-showcase.jpg"),
                new ProdSeed("DM-PLB-UPVC110", "SWR Soil & Waste uPVC Pipe 110mm (DEMO)", "plumbing-sanitary", "UNIT", 18.0, 690.0, 25, 2, true, "/images/materials/materials-depot-showcase.jpg"),
                new ProdSeed("DM-DOR-TEAK", "Seasoned Teak Veneer Main Door 2100x1050 (DEMO)", "timber-doors", "UNIT", 18.0, 24500.0, 1, 7, true, "/images/homes/traditional-indian-courtyard.jpg"),
                new ProdSeed("DM-WIN-UPVC", "uPVC Sliding Window Double Glazed 1500x1200 (DEMO)", "timber-doors", "UNIT", 18.0, 12800.0, 2, 7, true, "/images/homes/minimalist-glass-duplex.jpg"),
                new ProdSeed("DM-ROF-MANG", "Pressed Clay Mangalore Roof Tile Set (DEMO)", "roofing-sheets", "SQFT", 12.0, 74.0, 350, 4, false, "/images/homes/traditional-indian-courtyard.jpg"),
                new ProdSeed("DM-ROF-PERG", "Polycarbonate Architectural Solar Pergola Sheet (DEMO)", "roofing-sheets", "SQFT", 18.0, 165.0, 120, 4, true, "/images/landscaping/courtyard-pool-solar.jpg"),
                new ProdSeed("DM-KIT-MOD", "BWR Marine Ply Fluted Modular Kitchen Base (DEMO)", "kitchen-bathroom", "RFT", 18.0, 2650.0, 12, 10, true, "/images/interiors/luxury-living-kitchen.jpg"),
                new ProdSeed("DM-BTH-VAN", "Wall-Hung Ceramic Basin & Teak Vanity 750mm (DEMO)", "kitchen-bathroom", "UNIT", 18.0, 16200.0, 1, 5, true, "/images/interiors/luxury-living-kitchen.jpg"),
                new ProdSeed("DM-SOL-5KW", "5 kW Residential Rooftop Solar Inverter & Array Kit (DEMO)", "electrical-conduits", "UNIT", 12.0, 265000.0, 1, 7, true, "/images/landscaping/courtyard-pool-solar.jpg")
        );

        OffsetDateTime now = OffsetDateTime.now();
        for (ProdSeed ps : items) {
            SupplierProfileEntity sp = ps.isFixture() ? fixtures : ultra;
            if (productRepo.existsBySupplierProfileIdAndSkuIgnoreCase(sp.getId(), ps.sku())) {
                continue;
            }
            CategoryEntity cat = categoryRepo.findBySlug(ps.catSlug()).orElse(null);
            if (cat == null) continue;

            ProductEntity p = new ProductEntity();
            p.setId(UUID.nameUUIDFromBytes(("tn-prod-" + ps.sku()).getBytes()));
            p.setSupplierProfileId(sp.getId());
            p.setCategoryId(cat.getId());
            p.setSku(ps.sku());
            p.setName(ps.name());
            p.setDescription("Demonstration sample catalog item verified under pilot supplier profile.");
            p.setUomCode(ps.uom());
            p.setGstRate(BigDecimal.valueOf(ps.gst()));
            p.setStatus("PUBLISHED");
            p.setImageUrl(ps.img());
            p.setDemo(true);
            p.setCreatedAt(now);
            p.setUpdatedAt(now);
            productRepo.save(p);

            ProductVariantEntity v = new ProductVariantEntity();
            v.setId(UUID.nameUUIDFromBytes(("tn-var-" + ps.sku()).getBytes()));
            v.setProductId(p.getId());
            v.setVariantSku(ps.sku() + "-STD");
            v.setAttributesJson("{\"grade\":\"Standard Pilot\"}");
            v.setUnitPrice(BigDecimal.valueOf(ps.price()));
            v.setMinOrderQty(BigDecimal.valueOf(ps.moq()));
            v.setLeadTimeDays(ps.lead());
            v.setActive(true);
            variantRepo.save(v);
        }
    }

    private void seedFinanceDemoEcosystem() {
        if (financePartnerRepo.count() > 0) return;

        OffsetDateTime now = OffsetDateTime.now();
        UserEntity fUser = userRepo.findById(DEMO_FINANCE_USER_ID).orElseGet(() -> {
            UserEntity u = new UserEntity();
            u.setId(DEMO_FINANCE_USER_ID);
            u.setEmail("finance@deccanhfc.in");
            u.setPasswordHash(passwordEncoder.encode("TejasDemo@123!"));
            u.setFullName("Arjun Menon (Demo Finance Partner)");
            u.setPhone("9849066778");
            u.setStatus("ACTIVE");
            u.setEmailVerifiedAt(now);
            u.setCreatedAt(now);
            u.setUpdatedAt(now);
            return userRepo.save(u);
        });

        if (!userProfileRepo.existsById(fUser.getId())) {
            UserProfileEntity up = new UserProfileEntity();
            up.setUserId(fUser.getId());
            up.setPreferredLocale("en-IN");
            up.setPreferredUnitSystem("METRIC_MM");
            up.setUpdatedAt(now);
            userProfileRepo.save(up);
        }

        OrganizationEntity fOrg = orgRepo.findById(DEMO_FINANCE_ORG_ID).orElseGet(() -> {
            OrganizationEntity org = new OrganizationEntity();
            org.setId(DEMO_FINANCE_ORG_ID);
            org.setName("Deccan Housing Finance Desk (DEMO)");
            org.setSlug("deccan-housing-finance-demo");
            org.setOrgType("FINANCE_PARTNER");
            org.setGstin("36AAACD9999F1Z1");
            org.setPan("AAACD9999F");
            org.setStatus("ACTIVE");
            org.setPrimaryCityId(HYD_CITY_ID);
            org.setCreatedAt(now);
            org.setUpdatedAt(now);
            return orgRepo.save(org);
        });

        if (!membershipRepo.existsByOrganizationIdAndUserIdAndStatus(fOrg.getId(), fUser.getId(), "ACTIVE")) {
            OrganizationMembershipEntity mem = new OrganizationMembershipEntity();
            mem.setId(UUID.nameUUIDFromBytes("tn-mem-demo-fin".getBytes()));
            mem.setOrganizationId(fOrg.getId());
            mem.setUserId(fUser.getId());
            mem.setRoleId(ORG_OWNER_ROLE_ID);
            mem.setStatus("ACTIVE");
            mem.setJoinedAt(now);
            membershipRepo.save(mem);
        }

        FinancePartnerEntity partner = new FinancePartnerEntity();
        partner.setId(UUID.fromString("98000000-0000-4000-8000-000000000001"));
        partner.setOrganizationId(fOrg.getId());
        partner.setPartnerName("Deccan Housing Finance Corporation (DEMO)");
        partner.setInstitutionCategory("Housing Finance Company (Sample DEMO Partner)");
        partner.setServiceableCities("Hyderabad, Bengaluru, Pune, Visakhapatnam");
        partner.setRegulatoryRegistrationRef("DEMO-NHB-SAMPLE-001");
        partner.setVerificationStatus("DEMO");
        partner.setSupportEmail("finance@deccanhfc.in");
        partner.setSupportPhone("+91 40 4890 5500");
        partner.setDemo(true);
        partner.setCreatedAt(now);
        partner.setUpdatedAt(now);
        financePartnerRepo.save(partner);

        record ProdSpec(String cat, String title, double rMin, double rMax, int tenure, int ltv, String desc) {}
        List<ProdSpec> prods = List.of(
                new ProdSpec("HOME_PURCHASE", "Ready Residence Purchase Facility (DEMO)", 8.50, 9.45, 30, 80, "Sample home purchase structure for flats and completed villas"),
                new ProdSpec("HOME_CONSTRUCTION", "Stage-Linked Self-Construction Loan (DEMO)", 8.65, 9.75, 25, 80, "Disbursement linked to plinth, slab & finishing construction milestones"),
                new ProdSpec("PLOT_PURCHASE", "HMDA/RERA Residential Plot Finance (DEMO)", 9.10, 10.25, 15, 70, "Sample plot acquisition scheme in approved urban layouts"),
                new ProdSpec("PLOT_PLUS_CONSTRUCTION", "Composite Plot + Custom Build Program (DEMO)", 8.75, 9.85, 25, 75, "Combined plot purchase plus self-build BOQ tranche schedule"),
                new ProdSpec("HOME_RENOVATION", "Home Renovation & Kitchen Upgrade (DEMO)", 9.25, 10.75, 15, 75, "Remodeling, structural repair, and interior upgrade estimation"),
                new ProdSpec("HOME_EXTENSION", "Additional Floor / Extension Assistance (DEMO)", 9.15, 10.40, 15, 75, "Constructing G+1/G+2 upper living units on existing structure"),
                new ProdSpec("HOME_IMPROVEMENT", "Solar & Green Retrofit Finance (DEMO)", 8.95, 10.20, 10, 80, "Solar pergola, rainwater & waterproofing upgrade category"),
                new ProdSpec("BALANCE_TRANSFER", "Existing Home Loan Balance Transfer (DEMO)", 8.45, 9.25, 25, 75, "Refinancing assessment subject to lender track record"),
                new ProdSpec("LOAN_TOP_UP", "Top-Up Over Active Housing Facility (DEMO)", 9.00, 10.50, 15, 75, "Incremental funding for interior completion & furnishings")
        );
        for (int i = 0; i < prods.size(); i++) {
            ProdSpec ps = prods.get(i);
            FinanceProductEntity fp = new FinanceProductEntity();
            fp.setId(UUID.nameUUIDFromBytes(("tn-fin-prod-" + ps.cat()).getBytes()));
            fp.setFinancePartnerId(partner.getId());
            fp.setLoanCategory(ps.cat());
            fp.setProductTitle(ps.title());
            fp.setIndicativeRateMin(BigDecimal.valueOf(ps.rMin()));
            fp.setIndicativeRateMax(BigDecimal.valueOf(ps.rMax()));
            fp.setMaxTenureYears(ps.tenure());
            fp.setMaxLtvPercent(ps.ltv());
            fp.setEligibilitySummary(ps.desc());
            fp.setActive(true);
            fp.setDemo(true);
            fp.setCreatedAt(now);
            financeProductRepo.save(fp);
        }

        // Seed 1 sample consented loan enquiry for Finance Partner dashboard demonstration
        CustomerConsentEntity c1 = new CustomerConsentEntity();
        c1.setId(UUID.fromString("98100000-0000-4000-8000-000000000001"));
        c1.setSubjectEmail("srinivas.demo@example.in");
        c1.setConsentPurpose("LOAN_ASSISTANCE_PARTNER_REFERRAL");
        c1.setConsentVersion("v1.0");
        c1.setConsentGranted(true);
        c1.setConsentText("Sample DEMO consent record authorizing indicative finance assistance contact.");
        c1.setGrantedAt(now.minusDays(1));
        consentRepo.save(c1);

        LoanEnquiryEntity enq = new LoanEnquiryEntity();
        enq.setId(UUID.fromString("98200000-0000-4000-8000-000000000001"));
        enq.setReferenceCode("LNQ-DEMO01");
        enq.setConsentId(c1.getId());
        enq.setFinanceCategory("HOME_CONSTRUCTION");
        enq.setCityId(HYD_CITY_ID);
        enq.setPropertyLocation("Kokapet, Hyderabad");
        enq.setEstimatedPropertyValueInr(new BigDecimal("14000000.00"));
        enq.setConstructionBudgetInr(new BigDecimal("8500000.00"));
        enq.setRequestedLoanAmountInr(new BigDecimal("9500000.00"));
        enq.setEmploymentType("SALARIED");
        enq.setMonthlyIncomeRange("₹2,50,000 - ₹4,00,000");
        enq.setExistingEmiRange("₹15,000 - ₹30,000");
        enq.setCreditScoreRange("750+");
        enq.setIndicativeEligibleMinInr(new BigDecimal("8500000.00"));
        enq.setIndicativeEligibleMaxInr(new BigDecimal("12000000.00"));
        enq.setIndicativeMonthlyEmiInr(new BigDecimal("83952.00"));
        enq.setApplicantName("Srinivas Goud (DEMO)");
        enq.setApplicantEmail("srinivas.demo@example.in");
        enq.setApplicantPhone("9849099001");
        enq.setAssignedFinancePartnerId(partner.getId());
        enq.setStatus("REFERRED_TO_PARTNER");
        enq.setRequestedDocumentsNote("Architectural sanctioned plan + indicative construction BOQ");
        enq.setPartnerFollowUpNotes("Sample seeded DEMO record — do not treat as an approved loan offer.");
        enq.setDemo(true);
        enq.setCreatedAt(now.minusDays(1));
        enq.setUpdatedAt(now.minusHours(4));
        loanEnquiryRepo.save(enq);

        LoanEnquiryStatusHistoryEntity h1 = new LoanEnquiryStatusHistoryEntity();
        h1.setId(UUID.nameUUIDFromBytes("tn-lh-demo-1".getBytes()));
        h1.setLoanEnquiryId(enq.getId());
        h1.setFromStatus("SUBMITTED");
        h1.setToStatus("REFERRED_TO_PARTNER");
        h1.setActorEmail("system-seed@tejasnirman.in");
        h1.setNote("Routed to sample finance partner with customer consent record.");
        h1.setCreatedAt(now.minusHours(4));
        loanHistoryRepo.save(h1);
    }

    private void seedProcurementAndProjectSamples() {
        // Ensure at least 5 sample construction projects exist alongside BOQs, RFQs, quotations, and POs
        jdbc.update("""
            INSERT INTO projects (id, organization_id, code, name, city_id, site_address, status, total_budget, actual_spend) VALUES
                ('97000000-0000-4000-8000-000000000003', '91000000-0000-4000-8000-000000000001', 'HYD-KOK-303', 'Kokapet Atrium Villa (Framing Stage - DEMO)', '11111111-1111-4111-8111-111111111001', 'Plot 18, Neopolis, Kokapet, Hyderabad', 'ACTIVE', 18500000.0000, 4200000.0000),
                ('97000000-0000-4000-8000-000000000004', '91000000-0000-4000-8000-000000000001', 'HYD-NAR-404', 'Narsingi Solar Duplex (Foundation Stage - DEMO)', '11111111-1111-4111-8111-111111111001', 'Plot 7, Golden Mile, Narsingi, Hyderabad', 'ACTIVE', 13200000.0000, 2150000.0000),
                ('97000000-0000-4000-8000-000000000005', '91000000-0000-4000-8000-000000000001', 'HYD-KOM-505', 'Kompally Courtyard Bungalow (Finishing Stage - DEMO)', '11111111-1111-4111-8111-111111111001', 'Villa 12, Pine Grove, Kompally, Hyderabad', 'COMPLETED', 15800000.0000, 15100000.0000)
            ON CONFLICT (id) DO NOTHING
            """);

        jdbc.update("""
            INSERT INTO boqs (id, project_id, organization_id, title, version_number, status, notes, created_by_user_id)
            VALUES ('99000000-0000-4000-8000-000000000002', '97000000-0000-4000-8000-000000000003', '91000000-0000-4000-8000-000000000001', 'Kokapet Villa RCC & Framing BOQ (DEMO)', 1, 'APPROVED', 'Sample DEMO approved BOQ baseline', '90000000-0000-4000-8000-000000000001')
            ON CONFLICT (id) DO NOTHING
            """);

        jdbc.update("""
            INSERT INTO boq_sections (id, boq_id, organization_id, code, title, sort_order)
            VALUES ('99100000-0000-4000-8000-000000000003', '99000000-0000-4000-8000-000000000002', '91000000-0000-4000-8000-000000000001', 'SEC-RCC', 'Structural Steel & Concrete', 1)
            ON CONFLICT (id) DO NOTHING
            """);

        jdbc.update("""
            INSERT INTO boq_items (id, boq_section_id, organization_id, item_code, description, category_id, uom_code, estimated_qty, wastage_percent, target_unit_rate, is_estimate, mapped_product_id)
            VALUES ('99200000-0000-4000-8000-000000000003', '99100000-0000-4000-8000-000000000003', '91000000-0000-4000-8000-000000000001', 'RCC-STL-01', 'Fe-550D Seismic TMT Steel (DEMO)', '44444444-4444-4444-8444-444444440002', 'TON', 18.0000, 3.00, 58500.0000, FALSE, '96000000-0000-4000-8000-000000000003')
            ON CONFLICT (id) DO NOTHING
            """);

        jdbc.update("""
            INSERT INTO quotations (id, rfq_id, supplier_profile_id, organization_id, quote_number, valid_until, lead_time_days, subtotal_amount, tax_amount, shipping_amount, total_amount, status)
            VALUES ('99700000-0000-4000-8000-000000000001', '99300000-0000-4000-8000-000000000001', '95000000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001', 'QUO-HYD-1001', CURRENT_DATE + 15, 2, 178033.8000, 32046.0800, 4500.0000, 214579.8800, 'SUBMITTED')
            ON CONFLICT (id) DO NOTHING
            """);

        jdbc.update("""
            INSERT INTO quotation_items (id, quotation_id, rfq_item_id, product_variant_id, unit_price, tax_rate, quoted_qty, line_total, remarks)
            VALUES ('99710000-0000-4000-8000-000000000001', '99700000-0000-4000-8000-000000000001', '99400000-0000-4000-8000-000000000001', '96100000-0000-4000-8000-000000000002', 1380.0000, 18.00, 129.0100, 210079.8800, 'Patancheru depot immediate dispatch (DEMO)')
            ON CONFLICT (id) DO NOTHING
            """);

        jdbc.update("""
            INSERT INTO purchase_orders (id, organization_id, project_id, quotation_id, supplier_profile_id, po_number, revision_number, status, subtotal_amount, tax_amount, shipping_amount, total_amount, issued_at)
            VALUES ('99800000-0000-4000-8000-000000000001', '91000000-0000-4000-8000-000000000001', '97000000-0000-4000-8000-000000000003', '99700000-0000-4000-8000-000000000001', '95000000-0000-4000-8000-000000000001', 'PO-HYD-1001', 1, 'ISSUED', 178033.8000, 32046.0800, 4500.0000, 214579.8800, NOW() - INTERVAL '2 days')
            ON CONFLICT (id) DO NOTHING
            """);

        jdbc.update("""
            INSERT INTO purchase_order_items (id, purchase_order_id, boq_item_id, product_variant_id, description, uom_code, ordered_qty, received_qty, rejected_qty, unit_price, tax_rate, line_total)
            VALUES ('99810000-0000-4000-8000-000000000001', '99800000-0000-4000-8000-000000000001', '99200000-0000-4000-8000-000000000003', '96100000-0000-4000-8000-000000000003', 'Fe-550D Seismic TMT Steel Batch 1 (DEMO)', 'TON', 3.0000, 3.0000, 0.0000, 58500.0000, 18.00, 207090.0000)
            ON CONFLICT (id) DO NOTHING
            """);
    }
}
