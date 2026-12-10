package util;

import model.Library;

import java.util.List;

public record LoadResult(Library library, List<String> warnings, boolean firstRun) {
}
