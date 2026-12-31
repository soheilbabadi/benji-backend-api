"use client";

import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import Alert from "@mui/material/Alert";
import CircularProgress from "@mui/material/CircularProgress";
import Divider from "@mui/material/Divider";
import Grid from "@mui/material/Grid";
import Paper from "@mui/material/Paper";
import Typography from "@mui/material/Typography";
import ArrowForwardIcon from "@mui/icons-material/ArrowForward";
import AppLink from "@/components/Link";
import { ROUTES } from "@/config/navigation";
import { usePublicAdvertisement } from "../hooks/use-public-advertisements";
import { buildPublicAdvertisementInfo } from "../lib/advertisement-view";
import { ADVERTISEMENT_TYPE_LABELS, formatDate, formatLocation } from "../lib/format";
import AdvertisementGallery from "../components/AdvertisementGallery";
import AdvertisementInfoGrid from "../components/AdvertisementInfoGrid";
import ContactRevealPanel from "../components/ContactRevealPanel";

interface AdvertisementDetailViewProps {
  publicId: string;
}

/** Public (anonymous-friendly) detail view of one PUBLISHED advertisement. */
export default function AdvertisementDetailView({ publicId }: AdvertisementDetailViewProps) {
  const { data: ad, isLoading, isError } = usePublicAdvertisement(publicId);

  if (isLoading) {
    return (
      <Box sx={{ display: "flex", justifyContent: "center", py: 8 }}>
        <CircularProgress aria-label="در حال بارگذاری آگهی" />
      </Box>
    );
  }

  if (isError || !ad) {
    return (
      <Box>
        <Alert severity="error" sx={{ mb: 2 }}>
          آگهی موردنظر یافت نشد، منقضی شده یا در حال حاضر در دسترس نیست.
        </Alert>
        <Button
          component={AppLink}
          href={ROUTES.lostFound}
          startIcon={<ArrowForwardIcon />}
          color="inherit"
        >
          بازگشت به فهرست آگهی‌ها
        </Button>
      </Box>
    );
  }

  const title =
    ad.animalName ||
    `${ADVERTISEMENT_TYPE_LABELS[ad.advertisementType]} — ${formatLocation(ad.city, ad.area)}`;

  return (
    <Box>
      <Box sx={{ mb: 2 }}>
        <Button
          component={AppLink}
          href={ROUTES.lostFound}
          startIcon={<ArrowForwardIcon />}
          color="inherit"
          size="small"
        >
          بازگشت به فهرست آگهی‌ها
        </Button>
      </Box>

      <Grid container spacing={3}>
        <Grid size={{ xs: 12, md: 7 }}>
          <AdvertisementGallery
            publicId={ad.publicId}
            images={ad.images}
            alt={`تصویر آگهی ${title}`}
          />
        </Grid>

        <Grid size={{ xs: 12, md: 5 }}>
          <Typography variant="h5" component="h1" sx={{ fontWeight: 700, mb: 1 }}>
            {title}
          </Typography>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
            {ADVERTISEMENT_TYPE_LABELS[ad.advertisementType]} • {formatLocation(ad.city, ad.area)}
          </Typography>

          <Paper
            elevation={0}
            sx={{ p: 2.5, border: "1px solid", borderColor: "divider", borderRadius: 2, mb: 2 }}
          >
            <Typography variant="subtitle1" sx={{ fontWeight: 700, mb: 1 }}>
              توضیحات
            </Typography>
            <Typography variant="body2" sx={{ whiteSpace: "pre-line", lineHeight: 1.9 }}>
              {ad.description}
            </Typography>
            <Typography variant="caption" color="text.secondary" sx={{ display: "block", mt: 1.5 }}>
              {ad.advertisementType === "LOST" ? "تاریخ گم‌شدن" : "تاریخ پیدا شدن"}:{" "}
              {formatDate(ad.incidentAt)}
            </Typography>
          </Paper>

          <ContactRevealPanel advertisement={ad} />
        </Grid>

        <Grid size={{ xs: 12 }}>
          <Divider sx={{ my: 1 }} />
          <Paper
            elevation={0}
            sx={{ p: 2.5, border: "1px solid", borderColor: "divider", borderRadius: 2 }}
          >
            <Typography variant="subtitle1" sx={{ fontWeight: 700, mb: 2 }}>
              مشخصات آگهی
            </Typography>
            <AdvertisementInfoGrid items={buildPublicAdvertisementInfo(ad)} />
          </Paper>
        </Grid>
      </Grid>
    </Box>
  );
}
