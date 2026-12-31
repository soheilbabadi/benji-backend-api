"use client";

import Alert from "@mui/material/Alert";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import Grid from "@mui/material/Grid";
import Typography from "@mui/material/Typography";
import ArrowBackIcon from "@mui/icons-material/ArrowBack";
import AppLink from "@/components/Link";
import { ROUTES } from "@/config/navigation";
import { usePublicAdvertisements } from "../hooks/use-public-advertisements";
import AdvertisementCard from "./AdvertisementCard";
import AdvertisementCardSkeleton from "./AdvertisementCardSkeleton";

const HOME_ADS_COUNT = 4;

/**
 * Homepage section showing the most recently published Lost advertisements.
 * Uses the backend public search (`type=LOST`, sorted by publish date) and
 * handles loading, empty and error states.
 */
export default function HomeLostAdsSection() {
  const { data, isLoading, isError, refetch, isFetching } = usePublicAdvertisements({
    type: "LOST",
    page: 0,
    size: HOME_ADS_COUNT,
    sort: "publishedAt,desc",
  });

  const advertisements = data?.content ?? [];

  return (
    <Box sx={{ mt: 6 }}>
      <Box
        sx={{
          display: "flex",
          justifyContent: "space-between",
          alignItems: { xs: "flex-start", sm: "center" },
          flexDirection: { xs: "column", sm: "row" },
          gap: 1,
          mb: 2.5,
        }}
      >
        <Typography variant="h5" component="h2" sx={{ fontWeight: 700 }}>
          آگهی‌های حیوانات گمشده
        </Typography>
        <Button
          component={AppLink}
          href={ROUTES.lostFound}
          endIcon={<ArrowBackIcon />}
          size="small"
          color="primary"
        >
          مشاهده همه آگهی‌ها
        </Button>
      </Box>

      {isLoading ? (
        <Grid container spacing={2}>
          {Array.from({ length: HOME_ADS_COUNT }).map((_, index) => (
            <Grid key={index} size={{ xs: 12, sm: 6, md: 3 }}>
              <AdvertisementCardSkeleton />
            </Grid>
          ))}
        </Grid>
      ) : isError ? (
        <Alert
          severity="error"
          action={
            <Button color="inherit" size="small" loading={isFetching} onClick={() => refetch()}>
              تلاش دوباره
            </Button>
          }
        >
          خطا در دریافت آگهی‌های گمشده.
        </Alert>
      ) : advertisements.length === 0 ? (
        <Alert severity="info">هنوز آگهی گم‌شده‌ای منتشر نشده است.</Alert>
      ) : (
        <Grid container spacing={2}>
          {advertisements.map((advertisement) => (
            <Grid key={advertisement.publicId} size={{ xs: 12, sm: 6, md: 3 }}>
              <AdvertisementCard advertisement={advertisement} />
            </Grid>
          ))}
        </Grid>
      )}
    </Box>
  );
}
