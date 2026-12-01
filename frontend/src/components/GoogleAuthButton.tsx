import { useEffect, useRef, useState } from 'react'
import { GoogleLogin } from '@react-oauth/google'

interface GoogleAuthButtonProps {
  onAuthenticate: (credential: string) => void
  onError: (message: string) => void
}

export function GoogleAuthButton({ onAuthenticate, onError }: GoogleAuthButtonProps) {
  const buttonRef = useRef<HTMLDivElement>(null)
  const [buttonWidth, setButtonWidth] = useState(360)

  useEffect(() => {
    const container = buttonRef.current
    if (!container) return

    const observer = new ResizeObserver(() => {
      const width = Math.floor(container.getBoundingClientRect().width)
      if (width > 0) setButtonWidth((currentWidth) => currentWidth === width ? currentWidth : width)
    })

    observer.observe(container)
    return () => observer.disconnect()
  }, [])

  return (
    <div className="google-login-button" ref={buttonRef}>
      <GoogleLogin
        onSuccess={(response) => {
          if (!response.credential) {
            onError('Google không trả về thông tin xác thực hợp lệ.')
            return
          }
          onAuthenticate(response.credential)
        }}
        onError={() => onError('Không thể mở hoặc hoàn tất đăng nhập Google. Vui lòng thử lại.')}
        text="continue_with"
        theme="outline"
        shape="rectangular"
        size="large"
        width={buttonWidth}
      />
    </div>
  )
}
