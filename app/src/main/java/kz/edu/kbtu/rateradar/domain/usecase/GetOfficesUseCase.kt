package kz.edu.kbtu.rateradar.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kz.edu.kbtu.rateradar.domain.model.OfficeFilter
import kz.edu.kbtu.rateradar.domain.model.OfficeWithRate
import kz.edu.kbtu.rateradar.domain.model.SortOrder
import kz.edu.kbtu.rateradar.domain.repository.OfficeRepository

/**
 * Offices of the selected city that quote the selected currency,
 * filtered by the search text and sorted by the chosen order.
 */
class GetOfficesUseCase(private val officeRepository: OfficeRepository) {

    operator fun invoke(filter: OfficeFilter): Flow<List<OfficeWithRate>> =
        officeRepository.observeOffices(filter.city).map { offices ->
            val query = filter.query.trim()
            offices
                .filter { it.name.contains(query, ignoreCase = true) || it.address.contains(query, ignoreCase = true) }
                .mapNotNull { office ->
                    val rate = office.rateFor(filter.currency) ?: return@mapNotNull null
                    val distanceKm = filter.userLocation?.distanceKmTo(office.location)
                    OfficeWithRate(office, rate, distanceKm)
                }
                .sortedWith(comparatorFor(filter.sortOrder))
        }

    // When two offices have the same main rate, the one with the better other rate comes first.
    private fun comparatorFor(sortOrder: SortOrder): Comparator<OfficeWithRate> = when (sortOrder) {
        SortOrder.BEST_BUY -> compareByDescending<OfficeWithRate> { it.rate.buy }.thenBy { it.rate.sell }
        SortOrder.BEST_SELL -> compareBy<OfficeWithRate> { it.rate.sell }.thenByDescending { it.rate.buy }
        // Without a location all distances are unknown, so the best sell rate decides, as the location card says.
        SortOrder.NEAREST -> compareBy<OfficeWithRate> { it.distanceKm ?: Double.MAX_VALUE }.thenBy { it.rate.sell }
    }
}
