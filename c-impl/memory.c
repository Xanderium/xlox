
#include <stdlib.h>

#include "memory.h"

void* reallocate(void* pointer, size_t oldSize, size_t newSize) {
    // If given size is 0, free memory at pointer address
    if(newSize == 0) {
        free(pointer);
        return NULL;
    }

    // Otherwise, resize memory at pointer address
    void* result = realloc(pointer, newSize);
    // If no memory can be allocated, exit
    if(result = NULL) exit(1);
    return result;
}