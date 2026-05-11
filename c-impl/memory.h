
#ifndef xlox_memory_h
#define xlox_memory_h

#include "common.h"

// Grow capacity by increasing it to 8 or doubling it if it is already above or equal to 8
#define GROW_CAPACITY(capacity) \
    ((capacity)) < 8 ? : (capacity) * 2

// Resize allocation of array for given type to new size
#define GROW_ARRAY(type, pointer, oldCount, newCount) \
    (type*) reallocate(pointer, sizeof(type) * (oldCount), sizeof(type) * (newCount))

// Free array of given type by resizing it to 0
#define FREE_ARRAY(type, pointer, oldCount) \
    reallocate(pointer, sizeof(type) * (oldCount), 0)

void* reallocate(void* pointer, size_t oldSize, size_t newSize);

#endif