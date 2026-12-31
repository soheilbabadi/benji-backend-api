"use client";

import { useState } from "react";
import Alert from "@mui/material/Alert";
import Box from "@mui/material/Box";
import Chip from "@mui/material/Chip";
import CircularProgress from "@mui/material/CircularProgress";
import IconButton from "@mui/material/IconButton";
import Pagination from "@mui/material/Pagination";
import Paper from "@mui/material/Paper";
import Table from "@mui/material/Table";
import TableBody from "@mui/material/TableBody";
import TableCell from "@mui/material/TableCell";
import TableContainer from "@mui/material/TableContainer";
import TableHead from "@mui/material/TableHead";
import TableRow from "@mui/material/TableRow";
import Typography from "@mui/material/Typography";
import VisibilityOutlinedIcon from "@mui/icons-material/VisibilityOutlined";
import AppLink from "@/components/Link";
import { ROUTES } from "@/config/navigation";
import { useMyAdvertisements } from "../hooks/use-my-advertisements";
import {
  ADVERTISEMENT_STATUS_CHIP_COLORS,
  ADVERTISEMENT_STATUS_LABELS,
  ADVERTISEMENT_TYPE_LABELS,
  SPECIES_LABELS,
  formatDate,
  formatLocation,
} from "../lib/format";

const PAGE_SIZE = 10;

/** Owner management list: all advertisements belonging to the current user. */
export default function MyAdvertisementsPage() {
  const [page, setPage] = useState(0);
  const { data, isLoading, isError } = useMyAdvertisements({
    page,
    size: PAGE_SIZE,
  });

  const advertisements = data?.content ?? [];
  const totalPages = Math.max(1, data?.totalPages ?? 1);

  return (
    <Box>
      <Box sx={{ mb: 2 }}>
        <Typography variant="h5" component="h1" sx={{ fontWeight: 700, mb: 1 }}>
          آگهی‌های من
        </Typography>
        <Typography variant="body2" color="text.secondary">
          وضعیت و جزئیات آگهی‌های حیوانات گمشده و پیدا شده خود را اینجا مدیریت کنید.
        </Typography>
      </Box>

      {isLoading ? (
        <Box sx={{ display: "flex", justifyContent: "center", py: 8 }}>
          <CircularProgress aria-label="در حال بارگذاری آگهی‌ها" />
        </Box>
      ) : isError ? (
        <Alert severity="error">خطا در دریافت آگهی‌های شما. لطفاً دوباره تلاش کنید.</Alert>
      ) : advertisements.length === 0 ? (
        <Alert severity="info">هنوز آگهی‌ای ثبت نکرده‌اید.</Alert>
      ) : (
        <TableContainer
          component={Paper}
          elevation={0}
          sx={{ border: "1px solid", borderColor: "divider", borderRadius: 2 }}
        >
          <Table sx={{ minWidth: 720 }}>
            <TableHead>
              <TableRow>
                <TableCell>آگهی</TableCell>
                <TableCell>نوع</TableCell>
                <TableCell>وضعیت</TableCell>
                <TableCell>موقعیت</TableCell>
                <TableCell>تاریخ ثبت</TableCell>
                <TableCell align="center">عملیات</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {advertisements.map((ad) => (
                <TableRow key={ad.publicId} hover>
                  <TableCell sx={{ maxWidth: 260 }}>
                    <Typography variant="body2" sx={{ fontWeight: 700 }} noWrap>
                      {ad.animalName ||
                        `${SPECIES_LABELS[ad.species]} ${ADVERTISEMENT_TYPE_LABELS[ad.advertisementType]}`}
                    </Typography>
                    <Typography
                      variant="caption"
                      color="text.secondary"
                      sx={{ display: "block", overflow: "hidden", textOverflow: "ellipsis", whiteSpace: "nowrap" }}
                    >
                      {ad.description}
                    </Typography>
                  </TableCell>
                  <TableCell>
                    <Chip
                      label={ADVERTISEMENT_TYPE_LABELS[ad.advertisementType]}
                      size="small"
                      color={ad.advertisementType === "LOST" ? "error" : "warning"}
                      variant="outlined"
                    />
                  </TableCell>
                  <TableCell>
                    <Chip
                      label={ADVERTISEMENT_STATUS_LABELS[ad.status]}
                      size="small"
                      color={ADVERTISEMENT_STATUS_CHIP_COLORS[ad.status]}
                      variant="outlined"
                    />
                  </TableCell>
                  <TableCell>{formatLocation(ad.city, ad.area)}</TableCell>
                  <TableCell>{formatDate(ad.createdAt)}</TableCell>
                  <TableCell align="center">
                    <IconButton
                      component={AppLink}
                      href={ROUTES.myAdDetail(ad.publicId)}
                      aria-label="مشاهده جزئیات آگهی"
                    >
                      <VisibilityOutlinedIcon />
                    </IconButton>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}

      {data && data.totalPages > 1 ? (
        <Box sx={{ display: "flex", justifyContent: "center", mt: 3 }}>
          <Pagination
            count={totalPages}
            page={page + 1}
            onChange={(_, value) => setPage(value - 1)}
            color="primary"
          />
        </Box>
      ) : null}
    </Box>
  );
}
