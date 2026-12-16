package com.example.wordcurve.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.wordcurve.AppContainer
import com.example.wordcurve.WordCurveApplication

val CreationExtras.container: AppContainer
    get() = (this[APPLICATION_KEY] as WordCurveApplication).container

/** 用法：viewModel(factory = vmFactory { HomeViewModel(it.repository) }) */
inline fun <reified VM : ViewModel> vmFactory(
    crossinline create: (AppContainer) -> VM
): ViewModelProvider.Factory = viewModelFactory {
    initializer<VM> { create(this.container) }
}
