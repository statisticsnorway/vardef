package no.ssb.metadata.vardef.services.metrics

import jakarta.inject.Singleton
import no.ssb.metadata.vardef.integrations.dapla.services.DaplaTeamService
import no.ssb.metadata.vardef.integrations.vardok.repositories.VardokIdMappingRepository
import no.ssb.metadata.vardef.models.SavedVariableDefinition
import no.ssb.metadata.vardef.services.ValidityPeriodsService

@Singleton
class MigrationMetricsCalculator(
    private val vardokIdMappingRepository: VardokIdMappingRepository,
    private val validityPeriodsService: ValidityPeriodsService,
    private val daplaTeamService: DaplaTeamService,
) {
    /**
     * Counts migrated variable definitions grouped by their team's section code.
     */
    fun countMigratedVariablesBySection(
        variablesBySection: Map<String, List<SavedVariableDefinition>> = migratedVariablesBySection(),
    ): Map<String, Int> = variablesBySection.mapValues { (_, variables) -> variables.size }

    /**
     *  Counts the number of edited migrated variables per section.
     *  A variable is considered edited if `createdAt` differs from `lastUpdatedAt`.
     */
    fun countEditedMigratedBySection(
        variablesBySection: Map<String, List<SavedVariableDefinition>> = migratedVariablesBySection(),
    ): Map<String, Int> =
        variablesBySection.mapValues { (_, variables) ->
            variables.count { it.createdAt != it.lastUpdatedAt }
        }

    /**
     * Count total edited migrated variables
     */
    fun countTotalEditedMigrated(
        variablesBySection: Map<String, List<SavedVariableDefinition>> = migratedVariablesBySection(),
    ): Int = variablesBySection.values.sumOf { variables -> variables.count { it.createdAt != it.lastUpdatedAt } }

    /**
     * Returns migrated variable definitions grouped by their team's section code.
     */
    fun migratedVariablesBySection(): Map<String, List<SavedVariableDefinition>> =
        vardokIdMappingRepository
            .findAll()
            .map { (_, vardefId, _) ->
                validityPeriodsService
                    .getLatestPatchInLastValidityPeriod(vardefId)
            }.let { variables ->
                // One lookup per distinct team instead of one per variable
                val sectionByTeam =
                    variables
                        .map { it.owner.team }
                        .distinct()
                        .associateWith { team -> daplaTeamService.getTeam(team)?.section?.code ?: "Unknown" }
                variables.groupBy { sectionByTeam.getValue(it.owner.team) }
            }
}
