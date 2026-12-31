"use client";

import { useState } from "react";
import Alert from "@mui/material/Alert";
import Box from "@mui/material/Box";
import Grid from "@mui/material/Grid";
import MenuItem from "@mui/material/MenuItem";
import Pagination from "@mui/material/Pagination";
import TextField from "@mui/material/TextField";
import Typography from "@mui/material/Typography";
import { usePublicAdvertisements } from "../hooks/use-public-advertisements";
import AdvertisementCard from "../components/AdvertisementCard";
import AdvertisementCardSkeleton from "../components/AdvertisementCardSkeleton";
import AdvertisementFilters, {
  EMPTY_ADVERTISEMENT_FILTERS,
  type AdvertisementFilterValues,
} from "../components/AdvertisementFilters";
import {
  ADVERTISEMENT_SORT_OPTIONS,
  toPublicListParams,
  type AdvertisementSortValue,
} from "../lib/advertisement-query";

const PAGE_SIZE = 9;

/**
 * Public Lost advertisements page. Uses the backend's pagination, search and
 * sort parameters (`GET /api/public/lost-found/ads?type=LOST`); filtering is
 * never done client-side.
 */
export default function LostFoundPage() {
  const [page, setPage] = useState(0);
  const [sort, setSort] = useState<AdvertisementSortValue>("publishedAt,desc");
  const [filters, setFilters] = useState<AdvertisementFilterValues>(EMPTY_ADVERTISEMENT_FILTERS);

  const params = toPublicListParams(filters, page, PAGE_SIZE, sort);
  const { data, isLoading, isError, isFetching } = usePublicAdvertisements(params);

  const advertisements = data?.content ?? [];
  const totalPages = Math.max(1, data?.totalPages ?? 1);

  const applyFilters = (next: AdvertisementFilterValues) => {
    setFilters(next);
    setPage(0);
  };

  const resetFilters = () => {
    setFilters(EMPTY_ADVERTISEMENT_FILTERS);
    setPage(0);
  };

  return (
    <Box>
      <Box
        sx={{
          display: "flex",
          justifyContent: "space-between",
          alignItems: { xs: "flex-start", sm: "center" },
          flexDirection: { xs: "column", sm: "row" },
          gap: 1.5,
          mb: 3,
        }}
      >
        <Box>
          <Typography variant="h4" component="h1" sx={{ fontWeight: 700, mb: 1 }}>
            حیوانات گمشده
          </Typography>
          <Typography variant="body2" color="text.secondary">
            آگهی‌های منتشرشده حیوانات گمشده را ببینید و در بازگشت آن‌ها به خانه کمک کنید.
          </Typography>
        </Box>
        <TextField
          select
          size="small"
          label="مرتب‌سازی"
          value={sort}
          onChange={(event) => {
            setSort(event.target.value as AdvertisementSortValue);
            setPage(0);
          }}
          sx={{ minWidth: 190 }}
        >
          {ADVERTISEMENT_SORT_OPTIONS.map((option) => (
            <MenuItem key={option.value} value={option.value}>
              {option.label}
            </MenuItem>
          ))}
        </TextField>
      </Box>

      <AdvertisementFilters
        defaultValues={filters}
        onSubmit={applyFilters}
        onReset={resetFilters}
        disabled={isFetching}
      />

      {isLoading ? (
        <Grid container spacing={2}>
          {Array.from({ length: 6 }).map((_, index) => (
            <Grid key={index} size={{ xs: 12, sm: 6, md: 4 }}>
              <AdvertisementCardSkeleton />
            </Grid>
          ))}
        </Grid>
      ) : isError ? (
        <Alert severity="error">
          خطا در دریافت آگهی‌ها. لطفاً کمی بعد دوباره تلاش کنید.
        </Alert>
      ) : advertisements.length === 0 ? (
        <Alert severity="info">
          در حال حاضر آگهی گم‌شده‌ای مطابق فیلترهای انتخابی وجود ندارد.
        </Alert>
      ) : (
        <>
          <Grid container spacing={2}>
            {advertisements.map((advertisement) => (
              <Grid key={advertisement.publicId} size={{ xs: 12, sm: 6, md: 4 }}>
                <AdvertisementCard advertisement={advertisement} />
              </Grid>
            ))}
          </Grid>

          {totalPages > 1 ? (
            <Box sx={{ display: "flex", justifyContent: "center", mt: 4 }}>
              <Pagination
                count={totalPages}
                page={page + 1}
                onChange={(_, value) => setPage(value - 1)}
                color="primary"
              />
            </Box>
          ) : null}
        </>
      )}
    </Box>
  );
}
