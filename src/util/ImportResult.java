package util;

import java.util.List;

public record ImportResult(List<String[]> cards, List<String> warnings) {
}
