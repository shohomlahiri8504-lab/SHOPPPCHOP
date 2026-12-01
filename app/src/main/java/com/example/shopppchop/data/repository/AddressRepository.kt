package com.example.shopppchop.data.repository

import com.example.shopppchop.data.model.Address
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface AddressRepository {
    val addresses: StateFlow<List<Address>>
    val selectedAddress: StateFlow<Address?>
    fun addAddress(address: Address)
    fun updateAddress(address: Address)
    fun deleteAddress(id: String)
    fun selectAddress(address: Address)
}

class AddressRepositoryImpl : AddressRepository {
    private val initialAddresses = listOf(
        Address(
            id = "addr_1",
            title = "Home",
            name = "Rahul Sharma",
            phone = "+91 9876543210",
            pincode = "560038",
            addressLine = "123 MG Road, Indiranagar",
            city = "Bengaluru",
            state = "Karnataka",
            isDefault = true
        ),
        Address(
            id = "addr_2",
            title = "Office",
            name = "Rahul Sharma",
            phone = "+91 9876543210",
            pincode = "560103",
            addressLine = "Tech Park, Tower B, Outer Ring Road",
            city = "Bengaluru",
            state = "Karnataka",
            isDefault = false
        ),
        Address(
            id = "addr_3",
            title = "Parents",
            name = "Sharma Ji",
            phone = "+91 9123456789",
            pincode = "110054",
            addressLine = "45 Sector 14, Civil Lines",
            city = "New Delhi",
            state = "Delhi",
            isDefault = false
        )
    )

    private val _addresses = MutableStateFlow<List<Address>>(initialAddresses)
    override val addresses: StateFlow<List<Address>> = _addresses.asStateFlow()

    private val _selectedAddress = MutableStateFlow<Address?>(initialAddresses.firstOrNull { it.isDefault } ?: initialAddresses.firstOrNull())
    override val selectedAddress: StateFlow<Address?> = _selectedAddress.asStateFlow()

    override fun addAddress(address: Address) {
        val currentList = _addresses.value.toMutableList()
        val newAddr = if (address.isDefault) {
            // reset others
            for (i in currentList.indices) {
                currentList[i] = currentList[i].copy(isDefault = false)
            }
            address
        } else if (currentList.isEmpty()) {
            address.copy(isDefault = true)
        } else {
            address
        }
        currentList.add(newAddr)
        _addresses.value = currentList
        if (newAddr.isDefault || _selectedAddress.value == null) {
            _selectedAddress.value = newAddr
        }
    }

    override fun updateAddress(address: Address) {
        val currentList = _addresses.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == address.id }
        if (index != -1) {
            if (address.isDefault) {
                for (i in currentList.indices) {
                    currentList[i] = currentList[i].copy(isDefault = false)
                }
            }
            currentList[index] = address
            _addresses.value = currentList
            if (address.isDefault || _selectedAddress.value?.id == address.id) {
                _selectedAddress.value = address
            }
        }
    }

    override fun deleteAddress(id: String) {
        val currentList = _addresses.value.toMutableList()
        val removed = currentList.find { it.id == id }
        currentList.removeIf { it.id == id }
        if (removed?.isDefault == true && currentList.isNotEmpty()) {
            currentList[0] = currentList[0].copy(isDefault = true)
        }
        _addresses.value = currentList
        if (_selectedAddress.value?.id == id) {
            _selectedAddress.value = currentList.firstOrNull { it.isDefault } ?: currentList.firstOrNull()
        }
    }

    override fun selectAddress(address: Address) {
        _selectedAddress.value = address
    }
}
