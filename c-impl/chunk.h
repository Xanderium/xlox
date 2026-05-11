
#ifndef xlox_chunk_h
#define xlox_chunk_h

#include "common.h"

// Codes for each virtual operation
typedef enum {
	OP_RETURN,
} OpCode;

// Container for an array of bytes
typedef struct {
	int count;
	int capacity;
	uint8_t* code;
} Chunk;

// Initialize values of chunk
void initChunk(Chunk* chunk);
// Free chunk memory
void freeChunk(Chunk* chunk);
// Write a byte to the given chunk
void writeChunk(Chunk* chunk, uint8_t byte);

#endif
