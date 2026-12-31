"use client";

import Box from "@mui/material/Box";
import Typography from "@mui/material/Typography";
import Paper from "@mui/material/Paper";
import Button from "@mui/material/Button";
import Alert from "@mui/material/Alert";
import CircularProgress from "@mui/material/CircularProgress";
import AppLink from "@/components/Link";
import { ROUTES } from "@/config/navigation";
import { useAuth } from "@/features/auth/hooks/use-auth";
import type { PublicAdvertisementDto } from "../types/advertisement.types";
import { CONTACT_METHOD_LABELS } from "../lib/format";
import { getAdvertisementErrorMessage } from "../lib/advertisement-errors";
import { useRevealAdvertisementContact } from "../hooks/use-public-advertisements";

interface ContactRevealPanelProps {
  advertisement: PublicAdvertisementDto;
}

/**
 * Contact section of the public advertisement page. Public responses only
 * carry a masked phone; the full number requires an authenticated
 * `POST .../contact` call, which the backend rate-limits and audit-logs.
 */
export default function ContactRevealPanel({ advertisement }: ContactRevealPanelProps) {
  const { status } = useAuth();
  const reveal = useRevealAdvertisementContact();

  const isPhoneContact = advertisement.contactMethod === "PHONE";

  return (
    <Paper elevation={0} sx={{ p: 2.5, border: "1px solid", borderColor: "divider", borderRadius: 2 }}>
      <Typography variant="subtitle1" sx={{ fontWeight: 700, mb: 1 }}>
        اطلاعات تماس
      </Typography>
      <Typography variant="body2" color="text.secondary" sx={{ mb: 1.5 }}>
        روش تماس: {CONTACT_METHOD_LABELS[advertisement.contactMethod]}
      </Typography>

      {!isPhoneContact ? (
        <Alert severity="info">
          این آگهی‌دهنده تماس درون‌برنامه‌ای را انتخاب کرده است؛ شماره تلفنی برای نمایش ثبت نشده است.
        </Alert>
      ) : (
        <>
          {advertisement.maskedContactPhone ? (
            <Typography variant="body2" sx={{ mb: 1.5 }}>
              شماره تماس (نمایش محدودشده): {advertisement.maskedContactPhone}
            </Typography>
          ) : null}

          {reveal.data ? (
            <Alert severity="success">
              شماره تماس: {reveal.data.phone}
              <Typography variant="caption" component="div" sx={{ mt: 0.5 }}>
                لطفاً هنگام تماس بگویید که این آگهی را در بنجی دیده‌اید و از انتشار شماره خودداری کنید.
              </Typography>
            </Alert>
          ) : status === "loading" ? (
            <Box sx={{ display: "flex", justifyContent: "center", py: 1 }}>
              <CircularProgress size={24} aria-label="در حال بررسی وضعیت ورود" />
            </Box>
          ) : status !== "authenticated" ? (
            <Alert
              severity="info"
              action={
                <Button component={AppLink} href={ROUTES.login} color="inherit" size="small">
                  ورود
                </Button>
              }
            >
              برای مشاهده شماره تماس ابتدا وارد حساب کاربری خود شوید.
            </Alert>
          ) : (
            <>
              {reveal.error ? (
                <Alert severity="error" sx={{ mb: 1.5 }}>
                  {getAdvertisementErrorMessage(reveal.error)}
                </Alert>
              ) : null}
              <Box>
                <Button
                  variant="contained"
                  loading={reveal.isPending}
                  onClick={() => reveal.mutate(advertisement.publicId)}
                >
                  نمایش شماره تماس
                </Button>
              </Box>
            </>
          )}
        </>
      )}
    </Paper>
  );
}
