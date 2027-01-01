import type { AnimalSex, PublicAdvertisementListParams, Species } from "../types/advertisement.types";

/** Values of the advertisement filter form; all map to backend query params. */
export interface AdvertisementFilterValues {
  q: string;
  species: Species | "";
  sex: AnimalSex | "";
  city: string;
  area: string;
}

export const EMPTY_ADVERTISEMENT_FILTERS: AdvertisementFilterValues = {
  q: "",
  species: "",
  sex: "",
  city: "",
  area: "",
};

/** Backend-supported sort expressions offered in the Lost advertisements page. */
export const ADVERTISEMENT_SORT_OPTIONS = [
  { value: "publishedAt,desc", label: "جدیدترین انتشار" },
  { value: "incidentAt,desc", label: "جدیدترین تاریخ حادثه" },
] as const;

export type AdvertisementSortValue = (typeof ADVERTISEMENT_SORT_OPTIONS)[number]["value"];

/**
 * Builds the public search query from the filter form. Only backend-supported
 * parameters are sent; blank inputs are omitted so the backend treats them as
 * "no filter".
 */
export function toPublicListParams(
  filters: AdvertisementFilterValues,
  page: number,
  size: number,
  sort: AdvertisementSortValue,
): PublicAdvertisementListParams {
  const params: PublicAdvertisementListParams = {
    type: "LOST",
    page,
    size,
    sort,
  };
  const q = filters.q.trim();
  if (q) {
    params.q = q;
  }
  if (filters.species) {
    params.species = filters.species;
  }
  if (filters.sex) {
    params.sex = filters.sex;
  }
  const city = filters.city.trim();
  if (city) {
    params.city = city;
  }
  const area = filters.area.trim();
  if (area) {
    params.area = area;
  }
  return params;
}