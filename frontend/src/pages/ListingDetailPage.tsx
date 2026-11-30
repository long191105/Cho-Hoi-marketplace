import { useEffect, useState } from 'react'
import { ArrowLeft, ChevronLeft, ChevronRight, Heart, MapPin, MessageCircle, Phone, Share2, ShieldCheck, X } from 'lucide-react'
import type { Listing } from '../domain/Listing'
import { ListingCard } from '../components/ListingCard'
import { ReportButton } from '../components/ReportButton'
import type { MarketplaceApi } from '../services/MarketplaceApi'
import { formatImageUrl, getOriginalImageUrl } from '../services/ImageUrl'

interface ListingDetailPageProps {
  listing: Listing
  related: Listing[]
  saved: boolean
  currentUserId: string | null
  onBack: () => void
  onToggleSaved: (id: string) => void
  onOpen: (listing: Listing) => void
  onContact: () => void
  onSeller: () => void
  api: MarketplaceApi
  onRequireAuth: () => void
  onRevealPhone: (id: string) => Promise<string>
}

export function ListingDetailPage({ listing, related, saved, currentUserId, onBack, onToggleSaved, onOpen, onContact, onSeller, api, onRequireAuth, onRevealPhone }: ListingDetailPageProps) {
  const [phone, setPhone] = useState('')
  const [phoneError, setPhoneError] = useState('')
  const [isLoadingPhone, setIsLoadingPhone] = useState(false)
  const [shareMessage, setShareMessage] = useState('')
  const [activeImage, setActiveImage] = useState(0)
  const [isImageViewerOpen, setIsImageViewerOpen] = useState(false)
  const gallery = listing.images
  const activeImageIndex = Math.min(activeImage, gallery.length - 1)
  const conditionSpec = listing.specs.find((spec) => spec === 'Hàng mới' || spec === 'Đã sử dụng')
  const productSpecs = listing.specs.filter((spec) => spec !== conditionSpec)

  function moveImage(direction: -1 | 1) {
    if (gallery.length < 2) return
    setActiveImage((current) => (Math.min(current, gallery.length - 1) + direction + gallery.length) % gallery.length)
  }

  useEffect(() => {
    if (!isImageViewerOpen) return

    const previousOverflow = document.body.style.overflow
    document.body.style.overflow = 'hidden'
    function handleKeyDown(event: KeyboardEvent) {
      if (event.key === 'Escape') setIsImageViewerOpen(false)
      if (event.key === 'ArrowLeft' || event.key === 'ArrowRight') {
        event.preventDefault()
        const direction = event.key === 'ArrowLeft' ? -1 : 1
        setActiveImage((current) => (Math.min(current, gallery.length - 1) + direction + gallery.length) % gallery.length)
      }
    }

    window.addEventListener('keydown', handleKeyDown)
    return () => {
      document.body.style.overflow = previousOverflow
      window.removeEventListener('keydown', handleKeyDown)
    }
  }, [isImageViewerOpen, gallery.length])

  async function revealPhone() {
    if (phone) {
      setPhone('')
      return
    }
    setPhoneError('')
    setIsLoadingPhone(true)
    try {
      setPhone(await onRevealPhone(listing.id))
    } catch (error) {
      setPhoneError(error instanceof Error ? error.message : 'Không thể lấy số điện thoại người bán.')
    } finally {
      setIsLoadingPhone(false)
    }
  }

  async function shareListing() {
    const url = window.location.href
    try {
      if (navigator.share) {
        await navigator.share({ title: listing.title, text: `Xem tin đăng: ${listing.title}`, url })
        setShareMessage('Đã mở tùy chọn chia sẻ.')
        return
      }
      await navigator.clipboard.writeText(url)
      setShareMessage('Đã sao chép đường dẫn tin đăng.')
    } catch (error) {
      if (error instanceof DOMException && error.name === 'AbortError') return
      console.error('Không thể chia sẻ tin đăng.', error)
      setShareMessage('Không thể chia sẻ. Hãy sao chép đường dẫn trên thanh địa chỉ.')
    }
  }

  return (
    <div className="detail-page">
      <div className="breadcrumbs"><button onClick={onBack}><ArrowLeft size={14} /> Quay lại</button><span>/</span><span>{listing.category}</span><span>/</span><strong>{listing.title}</strong></div>
      <div className="detail-layout">
        <section className="detail-main">
          <div className="detail-gallery">
            <div className="detail-main-image">
              <button
                type="button"
                className="detail-main-image-trigger"
                aria-label={`Phóng to ảnh ${activeImageIndex + 1} của ${listing.title}`}
                onClick={() => setIsImageViewerOpen(true)}
              >
                <img src={formatImageUrl(gallery[activeImageIndex], 800)} alt={`${listing.title} - ảnh ${activeImageIndex + 1}`} />
              </button>
              {gallery.length > 1 && <>
                <button
                  type="button"
                  className="detail-gallery-arrow detail-gallery-arrow-previous"
                  aria-label="Xem ảnh trước"
                  onClick={() => moveImage(-1)}
                >
                  <ChevronLeft size={22} />
                </button>
                <button
                  type="button"
                  className="detail-gallery-arrow detail-gallery-arrow-next"
                  aria-label="Xem ảnh tiếp theo"
                  onClick={() => moveImage(1)}
                >
                  <ChevronRight size={22} />
                </button>
              </>}
              <span className="image-count">{activeImageIndex + 1} / {gallery.length}</span>
            </div>
            {gallery.length > 1 && <div className="detail-thumbnails" aria-label="Ảnh sản phẩm">
              {gallery.map((image, index) => <button
                key={`${index}-${image}`}
                type="button"
                className={index === activeImageIndex ? 'thumbnail-active' : ''}
                aria-label={`Xem ảnh ${index + 1} của ${listing.title}`}
                aria-pressed={index === activeImageIndex}
                onClick={() => setActiveImage(index)}
              >
                <img src={formatImageUrl(image, 400)} alt="" />
              </button>)}
            </div>}
          </div>
          {isImageViewerOpen && <div
            className="detail-image-viewer-backdrop"
            role="presentation"
            onClick={() => setIsImageViewerOpen(false)}
          >
            <section
              className="detail-image-viewer"
              role="dialog"
              aria-modal="true"
              aria-label={`Ảnh sản phẩm: ${listing.title}`}
              onClick={(event) => event.stopPropagation()}
            >
              <div className="detail-image-viewer-toolbar">
                <span>{activeImageIndex + 1} / {gallery.length}</span>
                <button type="button" aria-label="Đóng ảnh" onClick={() => setIsImageViewerOpen(false)}><X size={24} /></button>
              </div>
              <div className="detail-image-viewer-stage">
                <img src={getOriginalImageUrl(gallery[activeImageIndex])} alt={`${listing.title} - ảnh ${activeImageIndex + 1}`} />
                {gallery.length > 1 && <>
                  <button type="button" className="detail-image-viewer-arrow detail-image-viewer-previous" aria-label="Xem ảnh trước" onClick={() => moveImage(-1)}><ChevronLeft size={28} /></button>
                  <button type="button" className="detail-image-viewer-arrow detail-image-viewer-next" aria-label="Xem ảnh tiếp theo" onClick={() => moveImage(1)}><ChevronRight size={28} /></button>
                </>}
              </div>
              {gallery.length > 1 && <div className="detail-image-viewer-thumbnails" aria-label="Chọn ảnh sản phẩm">
                {gallery.map((image, index) => <button
                  key={`${index}-${image}`}
                  type="button"
                  className={index === activeImageIndex ? 'thumbnail-active' : ''}
                  aria-label={`Xem ảnh ${index + 1}`}
                  aria-pressed={index === activeImageIndex}
                  onClick={() => setActiveImage(index)}
                >
                  <img src={formatImageUrl(image, 240)} alt="" />
                </button>)}
              </div>}
            </section>
          </div>}
          <div className="detail-info-card">
            <div className="detail-category-row"><span>{listing.category}</span><span>{conditionSpec ?? listing.conditionLabel}</span><span>Đăng {listing.postedAt}</span></div>
            <h1>{listing.title}</h1>
            <div className="detail-price-row"><strong>{listing.priceLabel}</strong>{listing.giveaway ? <span className="giveaway-badge">Tặng miễn phí</span> : listing.negotiable && <span>Có thể thương lượng</span>}</div>
            <div className="detail-location-row"><MapPin size={16} />{listing.location}<span>·</span><span>{listing.views.toLocaleString('vi-VN')} lượt xem</span></div>
            <div className="detail-divider" />
            <h3>Mô tả chi tiết</h3>
            <p className="detail-description">{listing.description}</p>
            {productSpecs.length > 0 && <>
              <h3>Chi tiết sản phẩm</h3>
              <div className="specs-grid">{productSpecs.map((spec, index) => <div key={spec}><span>{['Chi tiết', 'Đặc điểm', 'Màu sắc'][index % 3]}</span><strong>{spec}</strong></div>)}</div>
            </>}
            <div className="detail-safe-note"><ShieldCheck size={18} /><span><strong>Giao dịch an toàn</strong> · Hẹn gặp nơi công cộng, kiểm tra kỹ món đồ trước khi thanh toán.</span></div>
          </div>
          <section className="related-section"><div className="section-title-row"><div><span className="section-eyebrow">CÓ THỂ BẠN CŨNG THÍCH</span><h2>Tin đăng tương tự</h2></div></div><div className="listing-grid">{related.slice(0, 4).map((item) => <ListingCard key={item.id} listing={item} saved={false} onOpen={onOpen} onToggleSaved={onToggleSaved} />)}</div></section>
        </section>
        <aside className="seller-sidebar">
          <div className="seller-card">
            <span className="seller-card-eyebrow">NGƯỜI BÁN</span>
            <button className="seller-profile-link" onClick={onSeller}><span className="avatar avatar-seller">{listing.sellerInitials}</span><span><strong>{listing.seller}</strong><small>Thành viên Chợ Hời</small></span></button>
            <div className="seller-stats"><span>Thông tin liên hệ chỉ hiển thị với thành viên đã đăng nhập.</span></div>
            <button className="seller-more-link" onClick={onSeller}>Xem hồ sơ & tin khác <span>→</span></button>
            <button className="contact-phone" onClick={() => void revealPhone()} disabled={isLoadingPhone}><Phone size={18} /><span><small>{isLoadingPhone ? 'Đang tải...' : phone ? 'Số điện thoại người bán' : 'Hiện số điện thoại'}</small><strong>{phone || '••• ••• •••'}</strong></span></button>
            {phoneError && <span className="contact-phone-error" role="alert">{phoneError}</span>}
            {currentUserId !== listing.sellerId
              ? <button className="contact-chat" onClick={onContact}><MessageCircle size={18} /> Chat với người bán</button>
              : <span className="contact-chat-owner">Đây là tin đăng của bạn</span>}
            <button type="button" className="detail-save" onClick={() => void shareListing()}><Share2 size={17} /> Chia sẻ tin này</button>
            {shareMessage && <span role="status">{shareMessage}</span>}
            <button className={`detail-save ${saved ? 'detail-save-active' : ''}`} onClick={() => onToggleSaved(listing.id)}><Heart size={17} fill={saved ? 'currentColor' : 'none'} />{saved ? 'Đã lưu tin' : 'Lưu tin này'}</button>
          </div>
          <ReportButton
            api={api}
            currentUserId={currentUserId}
            onRequireAuth={onRequireAuth}
            className="report-link"
            context={{
              sourceType: 'POST',
              label: `Báo cáo người dùng từ Tin đăng #${listing.id}`,
              reportedUserId: Number(listing.sellerId),
              postId: Number(listing.id),
            }}
          />
          <div className="buyer-tip"><span>✦ MẸO NHỎ</span><p>Đừng chuyển tiền trước khi xem hàng. Hẹn gặp ở nơi công cộng để giao dịch an toàn nhé!</p></div>
        </aside>
      </div>
    </div>
  )
}
