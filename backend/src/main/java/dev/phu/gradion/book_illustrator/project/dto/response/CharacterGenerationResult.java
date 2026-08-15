package dev.phu.gradion.book_illustrator.project.dto.response;

public record CharacterGenerationResult(
        String name,
        String prompt
) {
}

//[
//  {
//    "name": "Character A",
//    "prompt": "Detailed visual description..."
//  },
//  {
//    "name": "Character B",
//    "prompt": "Detailed visual description..."
//  }
//]