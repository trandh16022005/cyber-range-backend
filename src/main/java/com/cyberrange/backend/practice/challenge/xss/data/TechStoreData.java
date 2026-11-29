package com.cyberrange.backend.practice.challenge.xss.data;

import com.cyberrange.backend.practice.challenge.xss.dto.TechStoreResponse;
import com.cyberrange.backend.practice.challenge.xss.dto.TechStoreResponse.Product;
import com.cyberrange.backend.practice.challenge.xss.dto.TechStoreResponse.HttpRecord;
import com.cyberrange.backend.practice.challenge.xss.dto.TechStoreResponse.SourceFile;
import com.cyberrange.backend.practice.challenge.xss.dto.TechStoreResponse.IncidentReport;

import java.math.BigDecimal;
import java.util.List;

public final class TechStoreData {

    private TechStoreData() {
    }

    // ==================================================
    // CHALLENGE INFORMATION
    // ==================================================

    public static final String LAB_SLUG = "xss-techstore";

    public static final String CHALLENGE_NAME =
            "TechStore - Reflected XSS";

    public static final BigDecimal MAX_SCORE =
            new BigDecimal("100.00");

    public static final String OBJECTIVE = """
            TechStore is an online technology retailer.

            Recently, several customers reported unexpected
            behavior while using the product search feature.

            Your mission is to investigate the application,
            examine HTTP records, review source documentation,
            and identify the security issue.

            Submit the correct investigation result to unlock
            the hidden flag.
            """;

    // ==================================================
    // PRODUCT CATALOG
    // ==================================================

    private static final List<Product> PRODUCTS = List.of(

            new Product(
                    "P001",
                    "Mechanical Keyboard",
                    "Accessories",
                    new BigDecimal("89.00"),
                    "Mechanical keyboard with tactile switches "
                            + "and customizable backlighting.",
                    true
            ),

            new Product(
                    "P002",
                    "Gaming Mouse",
                    "Accessories",
                    new BigDecimal("49.00"),
                    "Ergonomic optical mouse with adjustable DPI.",
                    true
            ),

            new Product(
                    "P003",
                    "USB Security Key",
                    "Security",
                    new BigDecimal("35.00"),
                    "Hardware security key supporting "
                            + "modern authentication standards.",
                    true
            ),

            new Product(
                    "P004",
                    "Network Adapter",
                    "Networking",
                    new BigDecimal("29.00"),
                    "USB Ethernet adapter supporting "
                            + "Gigabit network connections.",
                    true
            ),

            new Product(
                    "P005",
                    "Wireless Router",
                    "Networking",
                    new BigDecimal("119.00"),
                    "Dual-band wireless router designed "
                            + "for home and office networks.",
                    false
            ),

            new Product(
                    "P006",
                    "Portable SSD",
                    "Storage",
                    new BigDecimal("79.00"),
                    "Portable solid-state drive with "
                            + "high-speed USB connectivity.",
                    true
            )
    );

    // ==================================================
    // HTTP INVESTIGATION RECORDS
    //
    // These are synthetic, non-executable training records.
    // ==================================================

    private static final List<HttpRecord> HTTP_RECORDS = List.of(

            new HttpRecord(
                    "REQ-001",
                    "2026-11-20T09:00:12Z",
                    "GET",
                    "/products",
                    200,
                    """
                    GET /products HTTP/1.1
                    Host: techstore.example
                    Accept: application/json
                    """,
                    """
                    HTTP/1.1 200 OK
                    Content-Type: application/json

                    {
                        "totalProducts": 6,
                        "status": "AVAILABLE"
                    }
                    """
            ),

            new HttpRecord(
                    "REQ-002",
                    "2026-11-20T09:02:35Z",
                    "GET",
                    "/search?q=keyboard",
                    200,
                    """
                    GET /search?q=keyboard HTTP/1.1
                    Host: techstore.example
                    Accept: application/json
                    """,
                    """
                    HTTP/1.1 200 OK
                    Content-Type: application/json

                    {
                        "query": "keyboard",
                        "resultCount": 1,
                        "productIds": ["P001"]
                    }
                    """
            ),

            new HttpRecord(
                    "REQ-003",
                    "2026-11-20T09:04:18Z",
                    "GET",
                    "/products/P003",
                    200,
                    """
                    GET /products/P003 HTTP/1.1
                    Host: techstore.example
                    """,
                    """
                    HTTP/1.1 200 OK
                    Content-Type: application/json

                    {
                        "id": "P003",
                        "name": "USB Security Key",
                        "inStock": true
                    }
                    """
            ),

            new HttpRecord(
                    "REQ-004",
                    "2026-11-20T09:06:42Z",
                    "GET",
                    "/search?q=monitor",
                    200,
                    """
                    GET /search?q=monitor HTTP/1.1
                    Host: techstore.example
                    """,
                    """
                    HTTP/1.1 200 OK
                    Content-Type: application/json

                    {
                        "query": "monitor",
                        "resultCount": 0,
                        "productIds": []
                    }
                    """
            ),

            new HttpRecord(
                    "REQ-005",
                    "2026-11-20T09:08:10Z",
                    "GET",
                    "/products/P999",
                    404,
                    """
                    GET /products/P999 HTTP/1.1
                    Host: techstore.example
                    """,
                    """
                    HTTP/1.1 404 Not Found
                    Content-Type: application/json

                    {
                        "message": "Product not found"
                    }
                    """
            ),

            new HttpRecord(
                    "REQ-006",
                    "2026-11-20T09:10:27Z",
                    "GET",
                    "/search?q=router",
                    200,
                    """
                    GET /search?q=router HTTP/1.1
                    Host: techstore.example
                    """,
                    """
                    HTTP/1.1 200 OK
                    Content-Type: application/json

                    {
                        "query": "router",
                        "resultCount": 1,
                        "productIds": ["P005"]
                    }
                    """
            ),

            new HttpRecord(
                    "REQ-007",
                    "2026-11-20T09:12:46Z",
                    "GET",
                    "/search?q=security-review",
                    200,
                    """
                    GET /search?q=security-review HTTP/1.1
                    Host: techstore.example
                    X-Trace-ID: TS-7842
                    """,
                    """
                    HTTP/1.1 200 OK
                    Content-Type: application/json

                    {
                        "query": "security-review",
                        "resultCount": 0,
                        "traceId": "TS-7842"
                    }

                    --- Historical security review ---
                    Review ID: REV-104
                    Component reference: CMP-SEARCH-02
                    Finding: Untrusted search input was reflected
                    in a historical page response without
                    appropriate output encoding.

                    Record type: Synthetic security finding
                    Persistence observed: No
                    """
            ),

            new HttpRecord(
                    "REQ-008",
                    "2026-11-20T09:14:03Z",
                    "GET",
                    "/products/P005",
                    200,
                    """
                    GET /products/P005 HTTP/1.1
                    Host: techstore.example
                    """,
                    """
                    HTTP/1.1 200 OK
                    Content-Type: application/json

                    {
                        "id": "P005",
                        "name": "Wireless Router",
                        "inStock": false
                    }
                    """
            ),

            new HttpRecord(
                    "REQ-009",
                    "2026-11-20T09:16:21Z",
                    "GET",
                    "/search?q=ssd",
                    200,
                    """
                    GET /search?q=ssd HTTP/1.1
                    Host: techstore.example
                    """,
                    """
                    HTTP/1.1 200 OK
                    Content-Type: application/json

                    {
                        "query": "ssd",
                        "resultCount": 1,
                        "productIds": ["P006"]
                    }
                    """
            ),

            new HttpRecord(
                    "REQ-010",
                    "2026-11-20T09:18:09Z",
                    "GET",
                    "/search",
                    400,
                    """
                    GET /search HTTP/1.1
                    Host: techstore.example
                    """,
                    """
                    HTTP/1.1 400 Bad Request
                    Content-Type: application/json

                    {
                        "message": "Search query is required"
                    }
                    """
            ),

            new HttpRecord(
                    "REQ-011",
                    "2026-11-20T09:20:32Z",
                    "GET",
                    "/categories",
                    200,
                    """
                    GET /categories HTTP/1.1
                    Host: techstore.example
                    """,
                    """
                    HTTP/1.1 200 OK
                    Content-Type: application/json

                    {
                        "categories": [
                            "Accessories",
                            "Security",
                            "Networking",
                            "Storage"
                        ]
                    }
                    """
            ),

            new HttpRecord(
                    "REQ-012",
                    "2026-11-20T09:22:15Z",
                    "GET",
                    "/search?q=mouse",
                    200,
                    """
                    GET /search?q=mouse HTTP/1.1
                    Host: techstore.example
                    """,
                    """
                    HTTP/1.1 200 OK
                    Content-Type: application/json

                    {
                        "query": "mouse",
                        "resultCount": 1,
                        "productIds": ["P002"]
                    }
                    """
            )
    );

    // ==================================================
    // SOURCE VIEWER
    //
    // Safe reference snippets and historical review notes.
    // These documents are displayed as plain text.
    // ==================================================

    private static final List<SourceFile> SOURCE_FILES = List.of(

            new SourceFile(
                    "SRC-001",
                    "SearchController.java",
                    "java",
                    "Receives product search requests.",
                    """
                    // Component: CMP-SEARCH-01
                    // Reference implementation

                    @GetMapping("/search")
                    public SearchResponse search(
                            @RequestParam String q
                    ) {
                        return productService.search(q);
                    }

                    /*
                     * Responsibility:
                     * Receive the search query and delegate
                     * product lookup to ProductService.
                     *
                     * Review result:
                     * No page rendering responsibility.
                     */
                    """
            ),

            new SourceFile(
                    "SRC-002",
                    "ProductService.java",
                    "java",
                    "Filters products by search keyword.",
                    """
                    // Component: CMP-PRODUCT-01
                    // Reference implementation

                    public List<Product> search(String query) {

                        String keyword = query
                                .toLowerCase(Locale.ROOT);

                        return products.stream()
                                .filter(product ->
                                    product.name()
                                        .toLowerCase(Locale.ROOT)
                                        .contains(keyword)
                                )
                                .toList();
                    }

                    /*
                     * Responsibility:
                     * Search the product catalog.
                     *
                     * Review result:
                     * No HTML rendering responsibility.
                     */
                    """
            ),

            new SourceFile(
                    "SRC-003",
                    "SearchResults.tsx",
                    "tsx",
                    "Displays the search keyword and results.",
                    """
                    // Component: CMP-SEARCH-02
                    // Current corrected reference

                    interface SearchResultsProps {
                        query: string
                        resultCount: number
                    }

                    function SearchResults({
                        query,
                        resultCount,
                    }: SearchResultsProps) {

                        return (
                            <section>
                                <h2>
                                    Results for: {query}
                                </h2>

                                <p>
                                    {resultCount} products found
                                </p>
                            </section>
                        )
                    }

                    /*
                     * Historical review reference: REV-104
                     *
                     * The previous implementation did not
                     * correctly separate untrusted search
                     * data from page markup.
                     *
                     * Current implementation:
                     * React text rendering.
                     *
                     * Historical implementation omitted.
                     */
                    """
            ),

            new SourceFile(
                    "SRC-004",
                    "ProductCard.tsx",
                    "tsx",
                    "Displays individual product information.",
                    """
                    // Component: CMP-PRODUCT-02
                    // Reference implementation

                    interface ProductCardProps {
                        name: string
                        price: number
                    }

                    function ProductCard({
                        name,
                        price,
                    }: ProductCardProps) {

                        return (
                            <article>
                                <h3>{name}</h3>
                                <p>{price.toFixed(2)} USD</p>
                            </article>
                        )
                    }

                    /*
                     * Responsibility:
                     * Render catalog product information.
                     *
                     * Review result:
                     * Product values rendered as text.
                     */
                    """
            )
    );

    // ==================================================
    // INCIDENT REPORTS
    // ==================================================

    private static final List<IncidentReport> INCIDENT_REPORTS =
            List.of(

                    new IncidentReport(
                            "INC-001",
                            "Product Availability Issue",
                            "2026-11-20T09:09:00Z",
                            "LOW",
                            """
                            A customer reported that a product
                            could not be found using its direct
                            product address.

                            The support team observed an HTTP
                            404 response.

                            No browser security anomaly was
                            reported.
                            """,
                            List.of(
                                    "REQ-003",
                                    "REQ-005"
                            )
                    ),

                    new IncidentReport(
                            "INC-002",
                            "Unexpected Search Page Behavior",
                            "2026-11-20T09:13:02Z",
                            "HIGH",
                            """
                            A security reviewer reported an
                            unexpected change in the search
                            page during a historical test.

                            The behavior was associated with
                            a specific search request.

                            Trace reference: TS-7842.

                            The behavior did not persist after
                            opening a new, unrelated request.

                            Further investigation of the
                            rendering component is required.
                            """,
                            List.of(
                                    "REQ-006",
                                    "REQ-007",
                                    "REQ-008"
                            )
                    ),

                    new IncidentReport(
                            "INC-003",
                            "Search Request Validation Error",
                            "2026-11-20T09:19:30Z",
                            "LOW",
                            """
                            A customer opened the search
                            endpoint without a search query.

                            The application returned an
                            HTTP 400 response.

                            The support team classified the
                            behavior as normal request
                            validation.
                            """,
                            List.of(
                                    "REQ-009",
                                    "REQ-010",
                                    "REQ-011"
                            )
                    )
            );

    // ==================================================
    // CHALLENGE HINTS
    // ==================================================

    private static final List<String> HINTS = List.of(

            """
            Start with the incident reports.

            Not every reported application problem is
            a security vulnerability.
            """,

            """
            Compare the trace references in the incident
            reports with the HTTP investigation records.
            """,

            """
            Review the responsibility of each source
            component.

            Consider the difference between reflected
            input, persistent data and safe text rendering.
            """
    );

    // ==================================================
    // SERVER-SIDE ANSWER KEY
    //
    // Never include these values in TechStoreResponse.
    // ==================================================

    public static final String EXPECTED_INCIDENT_ID =
            "INC-002";

    public static final String EXPECTED_HTTP_RECORD_ID =
            "REQ-007";

    public static final String EXPECTED_SOURCE_FILE_ID =
            "SRC-003";

    public static final String EXPECTED_ROOT_CAUSE =
            "REFLECTED_XSS";

    public static final String FLAG =
            "FLAG{techstore_7f29c4a8}";

    // ==================================================
    // POST-COMPLETION WRITE-UP
    // ==================================================

    public static final String WRITEUP = """
            TECHSTORE - REFLECTED XSS

            1. Incident identification

            INC-002 describes unexpected search page
            behavior associated with trace TS-7842.

            Unlike the other reports, this incident
            concerns a historical security finding.

            2. HTTP investigation

            REQ-007 contains the matching trace reference
            and historical security review REV-104.

            The finding describes untrusted search input
            reflected in a page response without suitable
            output encoding.

            3. Source analysis

            SRC-003 corresponds to component
            CMP-SEARCH-02.

            This component is responsible for displaying
            the search query and product results.

            The current reference implementation renders
            the query as React text.

            4. Root cause

            The historical finding is classified as
            Reflected Cross-Site Scripting.

            The evidence indicates that the behavior
            was associated with an individual request
            rather than persistent application data.

            5. Remediation

            - Treat all external input as untrusted.
            - Use safe text rendering.
            - Apply context-appropriate output encoding.
            - Avoid unnecessary raw HTML rendering.
            - Use Content Security Policy as an additional
              defense-in-depth measure.
            - Verify security behavior with regression tests.

            6. Learning outcome

            You correlated an incident report, an HTTP
            record and a source component to identify
            a historical Reflected XSS finding.

            This challenge uses synthetic evidence.
            No executable attack payload was required.
            """;

    // ==================================================
    // PUBLIC CHALLENGE DATA
    // ==================================================

    public static TechStoreResponse getChallenge() {

        return new TechStoreResponse(
                CHALLENGE_NAME,
                OBJECTIVE,
                PRODUCTS,
                HTTP_RECORDS,
                SOURCE_FILES,
                INCIDENT_REPORTS
        );
    }

    public static List<Product> getProducts() {
        return PRODUCTS;
    }

    public static List<HttpRecord> getHttpRecords() {
        return HTTP_RECORDS;
    }

    public static List<SourceFile> getSourceFiles() {
        return SOURCE_FILES;
    }

    public static List<IncidentReport> getIncidentReports() {
        return INCIDENT_REPORTS;
    }

    public static List<String> getHints() {
        return HINTS;
    }
}