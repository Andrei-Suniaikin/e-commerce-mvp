Key Tradeoffs:

1. Instead of one massive complex query, I implemented 3 distinct database calls (main results + 2 for facets).
It causes higher Network overhead, but avoids Cartesian Product Problem(Many to Many connection)

Non trivial decisions:

1. In `ProductService`, I implemented a check for `query.getResultType()`. Count query fails if it contains fetch joins 
so this way I check the result type of the query and don't add any criteria if it is a count query.
2. I decided not to use current brands in filtering product to let users see the brand facets for the other brands.

Edge cases:

1. Used `query.distinct(true)` when filtering by categories to prevent the same product from appearing multiple times 
in the search results due to its association with multiple categories.
2. If user inputs some strange query or sends us just a space, smth like this: " ", we just check if it's empty and don't 
add this to the criteria of the query. 
3. Used `Hibernate.initialize()` for product categories post-query to avoid N+1 issues while maintaining efficient
database-level pagination.

How to scale further:

1. Migrate from SQL `LIKE` to Elasticsearch or PostgreSQL Full-Text Search. This allows for indexing text data, 
fuzzy matching, and much faster search speeds.
2. Implement a caching layer (Redis) for the most frequent search queries and their corresponding facets.
3. Increase code coverage with Integration Tests using Testcontainers to verify database logic in an isolated PostgreSQL
environment.
4. Replace Offset-based pagination with Keyset (Cursor) Pagination to maintain constant performance on deep result pages.
5. Security, jwt tokens CORS restrictions
6. In future i would add logs based metrics to see the stats, for example what is the percentage of 200 Status code,
and another good thing is too add such a logic when we get more than x not 200 responses we can automatically 
create bug ticket(smth like Grafana)