"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import Box from "@mui/material/Box";
import Typography from "@mui/material/Typography";
import TextField from "@mui/material/TextField";
import InputAdornment from "@mui/material/InputAdornment";
import IconButton from "@mui/material/IconButton";
import Button from "@mui/material/Button";
import MenuItem from "@mui/material/MenuItem";
import Table from "@mui/material/Table";
import TableBody from "@mui/material/TableBody";
import TableCell from "@mui/material/TableCell";
import TableContainer from "@mui/material/TableContainer";
import TableHead from "@mui/material/TableHead";
import TableRow from "@mui/material/TableRow";
import Paper from "@mui/material/Paper";
import Dialog from "@mui/material/Dialog";
import DialogActions from "@mui/material/DialogActions";
import DialogContent from "@mui/material/DialogContent";
import DialogContentText from "@mui/material/DialogContentText";
import DialogTitle from "@mui/material/DialogTitle";
import CircularProgress from "@mui/material/CircularProgress";
import Alert from "@mui/material/Alert";
import Chip from "@mui/material/Chip";
import Pagination from "@mui/material/Pagination";
import SearchIcon from "@mui/icons-material/Search";
import AddIcon from "@mui/icons-material/Add";
import EditOutlinedIcon from "@mui/icons-material/EditOutlined";
import DeleteOutlinedIcon from "@mui/icons-material/DeleteOutlined";
import { ROUTES } from "@/config/navigation";
import { useToast } from "@/lib/toast-provider";
import { useAuth } from "@/features/auth/hooks/use-auth";
import { useBlogPosts, useDeleteBlogPost } from "@/features/blog/hooks/use-blog-posts";
import { formatDateTime, POST_STATUS_LABELS } from "@/features/blog/lib/format";
import { getApiErrorMessage } from "@/features/blog/lib/blog-errors";
import { BLOG_POST_STATUSES } from "@/features/blog/validation/blog.schema";
import type { BlogPostDto, BlogPostStatus } from "@/features/blog/types/blog.types";

const PAGE_SIZE = 10;

export default function BlogAdminPostsPage() {
  const router = useRouter();
  const { showToast } = useToast();
  const { userId } = useAuth();
  const [page, setPage] = useState(0);
  const [statusFilter, setStatusFilter] = useState<BlogPostStatus | "">("");
  const [search, setSearch] = useState("");
  const [searchInput, setSearchInput] = useState("");
  const [deleteTarget, setDeleteTarget] = useState<string | null>(null);

  const { data, isLoading, isError } = useBlogPosts({
    page,
    size: PAGE_SIZE,
    status: statusFilter || undefined,
  });
  const deletePost = useDeleteBlogPost();

  // Ownership-filtered actions: edit/delete are only offered for the current
  // user's own posts. The backend remains authoritative (author-or-admin);
  // this is a UI hint, not a security boundary.
  const canManage = (post: BlogPostDto): boolean =>
    userId != null && post.authorId === userId;

  // Local search filter over the current page (the API has no search param).
  const filtered = (data?.content ?? []).filter(
    (post) =>
      !search.trim() ||
      post.title.toLowerCase().includes(search.trim().toLowerCase()),
  );

  const handleConfirmDelete = () => {
    if (!deleteTarget) {
      return;
    }
    deletePost.mutate(deleteTarget, {
      onSuccess: () => {
        showToast("مقاله حذف شد.", "success");
        setDeleteTarget(null);
      },
      onError: (error) => {
        showToast(getApiErrorMessage(error), "error");
        setDeleteTarget(null);
      },
    });
  };

  return (
    <Box>
      <Box sx={{ display: "flex", justifyContent: "space-between", alignItems: "center", mb: 2, flexWrap: "wrap", gap: 1 }}>
        <Typography variant="h5" sx={{ fontWeight: 700 }}>
          مقالات
        </Typography>
        <Button
          variant="contained"
          startIcon={<AddIcon />}
          onClick={() => router.push(ROUTES.blogAdminNew)}
        >
          مقاله جدید
        </Button>
      </Box>

      <Box sx={{ display: "flex", gap: 2, mb: 2, flexWrap: "wrap" }}>
        <TextField
          label="جستجوی مقاله"
          size="small"
          value={searchInput}
          onChange={(e) => setSearchInput(e.target.value)}
          onKeyDown={(e) => {
            if (e.key === "Enter") {
              setSearch(searchInput.trim());
              setPage(0);
            }
          }}
          slotProps={{
            input: {
              startAdornment: (
                <InputAdornment position="start">
                  <SearchIcon fontSize="small" />
                </InputAdornment>
              ),
            },
          }}
        />
        <TextField
          select
          label="وضعیت"
          size="small"
          value={statusFilter}
          onChange={(e) => {
            setStatusFilter(e.target.value as BlogPostStatus | "");
            setPage(0);
          }}
          // `displayEmpty` prints the selected "همه" item as the field text —
          // without it an empty-string value renders nothing in the box.
          // `inputLabel.shrink` keeps the label permanently in the notched
          // position so it can never overlap that text on blur.
          slotProps={{ select: { displayEmpty: true }, inputLabel: { shrink: true } }}
          sx={{ minWidth: 160 }}
        >
          <MenuItem value="">همه</MenuItem>
          {BLOG_POST_STATUSES.map((s) => (
            <MenuItem key={s} value={s}>
              {POST_STATUS_LABELS[s]}
            </MenuItem>
          ))}
        </TextField>
      </Box>

      {isLoading ? (
        <Box sx={{ display: "flex", justifyContent: "center", py: 8 }}>
          <CircularProgress aria-label="در حال بارگذاری مقالات" />
        </Box>
      ) : isError ? (
        <Alert severity="error">خطا در دریافت مقالات.</Alert>
      ) : filtered.length === 0 ? (
        <Alert severity="info">مقاله‌ای یافت نشد.</Alert>
      ) : (
        <TableContainer component={Paper} elevation={0} sx={{ border: "1px solid", borderColor: "divider", borderRadius: 2 }}>
          <Table sx={{ minWidth: 640 }}>
            <TableHead>
              <TableRow>
                <TableCell>عنوان</TableCell>
                <TableCell>نویسنده</TableCell>
                <TableCell>وضعیت</TableCell>
                <TableCell>تاریخ</TableCell>
                <TableCell align="center">دیدگاه‌ها</TableCell>
                <TableCell align="center">عملیات</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {filtered.map((post) => (
                <TableRow key={post.id} hover>
                  <TableCell sx={{ maxWidth: 260, overflow: "hidden", textOverflow: "ellipsis", whiteSpace: "nowrap" }}>
                    {post.title}
                  </TableCell>
                  <TableCell>{post.authorName || "—"}</TableCell>
                  <TableCell>
                    <Chip
                      label={POST_STATUS_LABELS[post.blogPostStatus]}
                      size="small"
                      variant="outlined"
                      color={post.blogPostStatus === "PUBLISHED" ? "success" : "default"}
                    />
                  </TableCell>
                  <TableCell>{formatDateTime(post.createdAt)}</TableCell>
                  <TableCell align="center">
                    {post.commentsCount ?? 0}
                  </TableCell>
                  <TableCell align="center">
                    {canManage(post) ? (
                      <>
                        <IconButton
                          aria-label="ویرایش"
                          onClick={() => router.push(`${ROUTES.blogAdmin}/posts/${post.id}/edit`)}
                        >
                          <EditOutlinedIcon />
                        </IconButton>
                        <IconButton
                          aria-label="حذف"
                          color="error"
                          onClick={() => setDeleteTarget(post.id)}
                        >
                          <DeleteOutlinedIcon />
                        </IconButton>
                      </>
                    ) : (
                      <Typography variant="caption" color="text.secondary">
                        —
                      </Typography>
                    )}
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
            count={data.totalPages}
            page={page + 1}
            onChange={(_, value) => setPage(value - 1)}
            color="primary"
          />
        </Box>
      ) : null}

      <Dialog open={!!deleteTarget} onClose={() => setDeleteTarget(null)}>
        <DialogTitle>حذف مقاله</DialogTitle>
        <DialogContent>
          <DialogContentText>
            آیا از حذف این مقاله مطمئن هستید؟ این عمل قابل بازگشت نیست.
          </DialogContentText>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setDeleteTarget(null)}>انصراف</Button>
          <Button color="error" loading={deletePost.isPending} onClick={handleConfirmDelete}>
            حذف
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );
}