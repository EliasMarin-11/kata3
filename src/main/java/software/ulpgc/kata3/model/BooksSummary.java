package software.ulpgc.kata3.model;

import java.util.List;

public record BooksSummary(List<String> titles, int total, int newestYear) {
}