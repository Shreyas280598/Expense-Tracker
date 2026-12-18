package com.three.tech.expencetracker.ui.screens.splitwise

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.three.tech.expencetracker.R
import com.three.tech.expencetracker.domain.model.GroupMember
import com.three.tech.expencetracker.domain.model.GroupType
import com.three.tech.expencetracker.domain.model.OverallSplitOverview
import com.three.tech.expencetracker.domain.model.SplitGroup
import com.three.tech.expencetracker.domain.model.UserPreferences
import com.three.tech.expencetracker.domain.repository.PreferencesRepository
import com.three.tech.expencetracker.domain.repository.SplitwiseRepository
import com.three.tech.expencetracker.domain.usecase.DebtSimplifierUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SplitwiseUiState(
    val preferences: UserPreferences = UserPreferences(),
    val overview: OverallSplitOverview = OverallSplitOverview()
)

@HiltViewModel
class SplitwiseViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val splitwiseRepository: SplitwiseRepository,
    preferencesRepository: PreferencesRepository,
    private val debtSimplifierUseCase: DebtSimplifierUseCase
) : ViewModel() {

    val uiState: StateFlow<SplitwiseUiState> = combine(
        preferencesRepository.observePreferences(),
        splitwiseRepository.observeGroups(),
        splitwiseRepository.observeAllMembers(),
        splitwiseRepository.observeAllExpenses()
    ) { prefs, groups, members, expenses ->
        SplitwiseUiState(
            preferences = prefs,
            overview = debtSimplifierUseCase.computeOverallOverview(groups, members, expenses)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SplitwiseUiState()
    )

    fun createGroup(
        name: String,
        description: String,
        type: GroupType,
        friendNames: List<String>
    ) {
        viewModelScope.launch {
            val youLabel = appContext.getString(R.string.member_you)
            val members = buildList {
                add(GroupMember(groupId = 0L, name = youLabel, isCurrentUser = true))
                friendNames
                    .map { it.trim() }
                    .filter {
                        it.isNotEmpty() &&
                            !it.equals(youLabel, ignoreCase = true) &&
                            !it.equals("You", ignoreCase = true)
                    }
                    .distinctBy { it.lowercase() }
                    .forEach { friendName ->
                        add(GroupMember(groupId = 0L, name = friendName, isCurrentUser = false))
                    }
            }
            splitwiseRepository.createGroupWithMembers(
                group = SplitGroup(
                    name = name.trim(),
                    description = description.trim(),
                    type = type
                ),
                members = members
            )
        }
    }
}
