cmake_minimum_required(VERSION 3.22.1)
project("security_vault")

add_library(
    security_vault
    SHARED
    native_vault.cpp
)

# Strip symbol names in Release so exported internal helper symbols don't leak
set_target_properties(security_vault PROPERTIES
    CXX_STANDARD 17
    CXX_VISIBILITY_PRESET hidden
)

find_library(log-lib log)
target_link_libraries(security_vault ${log-lib})
