package com.lilianluca.ledgerly.model

// What was really spent in each expense category: its expenses minus its refunds.
// A category whose refunds are larger (paid last month, refunded this month) counts as 0,
// not as negative spending; it stays in the map, so it can still be shown with 0 Kč.
// Pass the transactions of one period; other types (income, transfers) are ignored.
fun List<Transaction>.netSpendingByCategory(): Map<Category, Long> = this
    .filter { it.type == TransactionType.EXPENSE || it.type == TransactionType.REFUND }
    .groupBy { it.category }
    // Expenses and refunds always have a category; this only satisfies the non-null type.
    .mapNotNull { (category, items) ->
        category?.let {
            val net = items.sumOf { t ->
                if (t.type ==
                    TransactionType.REFUND
                ) {
                    -t.amount
                } else {
                    t.amount
                }
            }
            it to net.coerceAtLeast(0)
        }
    }
    .toMap()
