"use client";

import { useRef, useState } from "react";
import { useRouter } from "next/navigation";
import Alert from "@mui/material/Alert";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import Chip from "@mui/material/Chip";
import CircularProgress from "@mui/material/CircularProgress";
import Divider from "@mui/material/Divider";
import Grid from "@mui/material/Grid";
import Paper from "@mui/material/Paper";
import Typography from "@mui/material/Typography";
import ArrowForwardIcon from "@mui/icons-material/ArrowForward";
import EditOutlinedIcon from "@mui/icons-material/EditOutlined";
import DeleteOutlinedIcon from "@mui/icons-material/DeleteOutlined";
import PaymentsOutlinedIcon from "@mui/icons-material/PaymentsOutlined";
import SendOutlinedIcon from "@mui/icons-material/SendOutlined";
import PetsOutlinedIcon from "@mui/icons-material/PetsOutlined";
import AppLink from "@/components/Link";
import { ROUTES } from "@/config/navigation";
import { useToast } from "@/lib/toast-provider";
import {
  useInitiateLostPayment,
  useMyAdvertisement,
  useResubmitMyAdvertisement,
} from "../hooks/use-my-advertisements";
import { buildManagedAdvertisementInfo } from "../lib/advertisement-view";
import { getAdvertisementErrorMessage } from "../lib/advertisement-errors";
import { createIdempotencyKey } from "../lib/idempotency";
import {
  ADVERTISEMENT_STATUS_CHIP_COLORS,
  ADVERTISEMENT_STATUS_LABELS,
  ADVERTISEMENT_TYPE_LABELS,
  SPECIES_LABELS,
  formatDateTime,
  formatLocation,
} from "../lib/format";
import AdvertisementGallery from "../components/AdvertisementGallery";
import AdvertisementInfoGrid from "../components/AdvertisementInfoGrid";
import EditAdvertisementDialog from "../components/EditAdvertisementDialog";
import ResolveAdvertisementDialog from "../components/ResolveAdvertisementDialog";
import DeleteAdvertisementDialog from "../components/DeleteAdvertisementDialog";

interface ManagedAdvertisementDetailPageProps {
  publicId: string;
}

/**
 * Owner management detail page. Actions mirror the backend lifecycle exactly:
 * edit/resubmit only while REJECTED, payment only for LOST ads awaiting
 * payment, resolve only while PUBLISHED, and delete for any owned ad.
 */
export default function ManagedAdvertisementDetailPage({
  publicId,
}: ManagedAdvertisementDetailPageProps) {
  const router = useRouter();
  const { showToast } = useToast();
  const { data: ad, isLoading, isError } = useMyAdvertisement(publicId);
  const resubmit = useResubmitMyAdvertisement();
  const payment = useInitiateLostPayment();
  const [editing, setEditing] = useState(false);
  const [resolving, setResolving] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const paymentKeyRef = useRef<string | null>(null);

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
          آگهی موردنظر یافت نشد یا به شما تعلق ندارد.
        </Alert>
        <Button
          component={AppLink}
          href={ROUTES.myAds}
          startIcon={<ArrowForwardIcon />}
          color="inherit"
        >
          بازگشت به آگهی‌های من
        </Button>
      </Box>
    );
  }

  const title =
    ad.animalName || `${SPECIES_LABELS[ad.species]} ${ADVERTISEMENT_TYPE_LABELS[ad.advertisementType]}`;
  const isPublished = ad.status === "PUBLISHED";

  const handleResubmit = () => {
    resubmit.mutate(ad.publicId, {
      onSuccess: () => showToast("آگهی برای بررسی دوباره ارسال شد.", "success"),
      onError: (error) => showToast(getAdvertisementErrorMessage(error), "error"),
    });
  };

  const handlePayment = () => {
    // Reuse one idempotency key for retries so a repeated click cannot create
    // a second payment request for the same advertisement.
    paymentKeyRef.current ??= createIdempotencyKey();
    payment.mutate(
      { publicId: ad.publicId, idempotencyKey: paymentKeyRef.current },
      {
        onSuccess: (response) => {
          if (response.gatewayUrl) {
            window.location.assign(response.gatewayUrl);
            return;
          }
          showToast("لینک پرداخت در دسترس نیست. لطفاً دوباره تلاش کنید.", "error");
        },
        onError: (error) => showToast(getAdvertisementErrorMessage(error), "error"),
      },
    );
  };

  return (
    <Box>
      <Box sx={{ mb: 2 }}>
        <Button
          component={AppLink}
          href={ROUTES.myAds}
          startIcon={<ArrowForwardIcon />}
          color="inherit"
          size="small"
        >
          بازگشت به آگهی‌های من
        </Button>
      </Box>
      <Box
        sx={{
          display: "flex",
          justifyContent: "space-between",
          alignItems: { xs: "flex-start", md: "center" },
          flexDirection: { xs: "column", md: "row" },
          gap: 2,
          mb: 2,
        }}
      >
        <Box>
          <Typography variant="h5" component="h1" sx={{ fontWeight: 700, mb: 0.5 }}>
            {title}
          </Typography>
          <Box sx={{ display: "flex", gap: 1, flexWrap: "wrap" }}>
            <Chip
              label={ADVERTISEMENT_TYPE_LABELS[ad.advertisementType]}
              size="small"
              color={ad.advertisementType === "LOST" ? "error" : "warning"}
              variant="outlined"
            />
            <Chip
              label={ADVERTISEMENT_STATUS_LABELS[ad.status]}
              size="small"
              color={ADVERTISEMENT_STATUS_CHIP_COLORS[ad.status]}
              variant="outlined"
            />
          </Box>
        </Box>

        <Box sx={{ display: "flex", gap: 1, flexWrap: "wrap" }}>
          {ad.petId ? (
            <Button
              component={AppLink}
              href={`${ROUTES.pets}/${ad.petId}`}
              variant="outlined"
              startIcon={<PetsOutlinedIcon />}
            >
              پروفایل حیوان
            </Button>
          ) : null}

          {ad.status === "REJECTED" ? (
            <>
              <Button
                variant="outlined"
                startIcon={<EditOutlinedIcon />}
                onClick={() => setEditing(true)}
              >
                ویرایش آگهی
              </Button>
              <Button
                variant="contained"
                startIcon={<SendOutlinedIcon />}
                loading={resubmit.isPending}
                onClick={handleResubmit}
              >
                ارسال دوباره برای بررسی
              </Button>
            </>
          ) : null}

          {ad.status === "PAYMENT_PENDING" && ad.advertisementType === "LOST" ? (
            <Button
              variant="contained"
              color="warning"
              startIcon={<PaymentsOutlinedIcon />}
              loading={payment.isPending}
              onClick={handlePayment}
            >
              پرداخت و انتشار آگهی
            </Button>
          ) : null}

          {isPublished ? (
            <Button
              component={AppLink}
              href={ROUTES.lostFoundDetail(ad.publicId)}
              variant="outlined"
            >
              مشاهده صفحه عمومی
            </Button>
          ) : null}

          {isPublished ? (
            <Button variant="contained" color="success" onClick={() => setResolving(true)}>
              {ad.advertisementType === "LOST" ? "آگهی پیدا شد" : "آگهی تحویل داده شد"}
            </Button>
          ) : null}

          {!isPublished ? (
            <Button
              variant="outlined"
              color="error"
              startIcon={<DeleteOutlinedIcon />}
              onClick={() => setDeleting(true)}
            >
              حذف آگهی
            </Button>
          ) : null}
        </Box>
      </Box>

      {ad.status === "PAYMENT_PENDING" ? (
        <Alert severity="warning" sx={{ mb: 2 }}>
          آگهی تأیید شده و در انتظار پرداخت است. پس از تأیید مدیر، ۴۸ ساعت برای پرداخت فرصت
          دارید و پس از پرداخت موفق، آگهی به مدت ۳۰ روز منتشر می‌شود.
        </Alert>
      ) : null}
      {ad.status === "UNDER_REVIEW" ? (
        <Alert severity="info" sx={{ mb: 2 }}>
          آگهی در صف بررسی مدیران است. پس از تأیید، در صورت نیاز امکان پرداخت فعال می‌شود.
        </Alert>
      ) : null}
      {ad.status === "REJECTED" ? (
        <Alert severity="error" sx={{ mb: 2 }}>
          آگهی شما رد شده است. می‌توانید اطلاعات آگهی را ویرایش کرده و دوباره برای بررسی ارسال
          کنید.
        </Alert>
      ) : null}
      {ad.status === "PUBLISHED" ? (
        <Alert severity="success" sx={{ mb: 2 }}>
          آگهی شما منتشر شده و برای بازدیدکنندگان قابل مشاهده است.
        </Alert>
      ) : null}
      {ad.status === "EXPIRED" ? (
        <Alert severity="info" sx={{ mb: 2 }}>
          مدت نمایش این آگهی (۳۰ روز) به پایان رسیده است.
        </Alert>
      ) : null}
      {ad.status === "DEACTIVATED" ? (
        <Alert severity="warning" sx={{ mb: 2 }}>
          این آگهی توسط مدیران غیرفعال شده است.
        </Alert>
      ) : null}

      <Grid container spacing={3}>
        <Grid size={{ xs: 12, md: 6 }}>
          {isPublished ? (
            <AdvertisementGallery
              publicId={ad.publicId}
              images={ad.images}
              alt={`تصویر آگهی ${title}`}
            />
          ) : (
            <Paper
              elevation={0}
              sx={{
                p: 3,
                height: "100%",
                minHeight: 220,
                border: "1px solid",
                borderColor: "divider",
                borderRadius: 2,
                display: "flex",
                alignItems: "center",
                justifyContent: "center",
              }}
            >
              <Typography variant="body2" color="text.secondary" align="center">
                پیش‌نمایش تصویر آگهی پس از انتشار و تأیید نهایی در دسترس خواهد بود.
              </Typography>
            </Paper>
          )}
        </Grid>
        <Grid size={{ xs: 12, md: 6 }}>
          <Paper
            elevation={0}
            sx={{
              p: 2.5,
              border: "1px solid",
              borderColor: "divider",
              borderRadius: 2,
              height: "100%",
            }}
          >
            <Typography variant="subtitle1" sx={{ fontWeight: 700, mb: 1 }}>
              توضیحات
            </Typography>
            <Typography variant="body2" sx={{ whiteSpace: "pre-line", lineHeight: 1.9, mb: 1.5 }}>
              {ad.description}
            </Typography>
            <Typography variant="caption" color="text.secondary">
              موقعیت: {formatLocation(ad.city, ad.area)} — تاریخ ثبت: {formatDateTime(ad.createdAt)}
            </Typography>
          </Paper>
        </Grid>
        <Grid size={{ xs: 12 }}>
          <Divider sx={{ my: 1 }} />
          <Paper
            elevation={0}
            sx={{ p: 2.5, border: "1px solid", borderColor: "divider", borderRadius: 2 }}
          >
            <Typography variant="subtitle1" sx={{ fontWeight: 700, mb: 2 }}>
              جزئیات آگهی
            </Typography>
            <AdvertisementInfoGrid items={buildManagedAdvertisementInfo(ad)} />
          </Paper>
        </Grid>
      </Grid>

      <EditAdvertisementDialog
        advertisement={ad}
        open={editing}
        onClose={() => setEditing(false)}
      />
      <ResolveAdvertisementDialog
        advertisement={ad}
        open={resolving}
        onClose={() => setResolving(false)}
        onResolved={() => router.replace(ROUTES.myAds)}
      />
      <DeleteAdvertisementDialog
        advertisement={ad}
        open={deleting}
        onClose={() => setDeleting(false)}
        onDeleted={() => router.replace(ROUTES.myAds)}
      />

    </Box>
  );
}
