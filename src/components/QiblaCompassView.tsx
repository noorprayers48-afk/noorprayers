import React, { useEffect, useState } from 'react';
import { Compass, MapPin } from 'lucide-react';
import { calculateKaabaDistanceKm, calculateQiblaBearing } from '../core/prayerEngine';
import type { UserSettings } from '../core/types';
import type { UILocaleStrings } from '../core/strings';

interface QiblaCompassViewProps {
  settings: UserSettings;
  strings: UILocaleStrings;
  onOpenLocationSettings: () => void;
}

export const QiblaCompassView: React.FC<QiblaCompassViewProps> = ({
  settings,
  strings,
  onOpenLocationSettings,
}) => {
  const isBn = settings.language === 'bn';
  const bearing = calculateQiblaBearing(settings.location.latitude, settings.location.longitude);
  const distanceKm = calculateKaabaDistanceKm(settings.location.latitude, settings.location.longitude);

  const [heading, setHeading] = useState<number>(0);
  const [sensorActive, setSensorActive] = useState<boolean>(false);

  useEffect(() => {
    const handleOrientation = (event: DeviceOrientationEvent) => {
      const webkitHeading = (event as DeviceOrientationEvent & { webkitCompassHeading?: number })
        .webkitCompassHeading;
      if (typeof webkitHeading === 'number' && !Number.isNaN(webkitHeading)) {
        setHeading(webkitHeading);
        setSensorActive(true);
      } else if (typeof event.alpha === 'number') {
        setHeading((360 - event.alpha) % 360);
        setSensorActive(true);
      }
    };

    window.addEventListener('deviceorientationabsolute', handleOrientation as EventListener, true);
    window.addEventListener('deviceorientation', handleOrientation, true);
    return () => {
      window.removeEventListener('deviceorientationabsolute', handleOrientation as EventListener, true);
      window.removeEventListener('deviceorientation', handleOrientation, true);
    };
  }, []);

  const relativeAngle = ((bearing - heading + 360) % 360);
  const isAligned = relativeAngle < 5 || relativeAngle > 355;

  return (
    <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-stretch">
      <section className="lg:col-span-7 rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-6 sm:p-8 flex flex-col items-center justify-center">
        <div className="w-full flex items-center justify-between text-xs text-[#526961] dark:text-[#A7F3D0] mb-6">
          <span className="inline-flex items-center gap-1.5">
            <MapPin className="w-3.5 h-3.5" />
            {settings.location.cityName}, {settings.location.countryName}
          </span>
          <span className="font-mono-tabular">
            {settings.location.latitude.toFixed(3)}°, {settings.location.longitude.toFixed(3)}°
          </span>
        </div>

        {/* SVG Qibla Compass Dial */}
        <div className="relative w-64 h-64 sm:w-72 sm:h-72 flex items-center justify-center">
          <svg viewBox="0 0 260 260" className="w-full h-full">
            <circle
              cx="130"
              cy="130"
              r="118"
              fill="none"
              stroke="currentColor"
              strokeWidth="2"
              className="text-[#D4AF37]/40"
            />
            <circle
              cx="130"
              cy="130"
              r="98"
              fill="none"
              stroke="currentColor"
              strokeWidth="1"
              strokeDasharray="4 4"
              className="text-[#064E3B]/25 dark:text-[#A7F3D0]/25"
            />

            {/* Cardinal Marks */}
            <text x="130" y="26" textAnchor="middle" className="fill-current text-xs font-semibold text-[#526961] dark:text-[#A7F3D0]">
              N
            </text>
            <text x="240" y="134" textAnchor="middle" className="fill-current text-xs text-[#526961] dark:text-[#A7F3D0]">
              E
            </text>
            <text x="130" y="246" textAnchor="middle" className="fill-current text-xs text-[#526961] dark:text-[#A7F3D0]">
              S
            </text>
            <text x="20" y="134" textAnchor="middle" className="fill-current text-xs text-[#526961] dark:text-[#A7F3D0]">
              W
            </text>

            {/* Qibla Pointer */}
            <g transform={`rotate(${relativeAngle} 130 130)`} style={{ transition: 'transform 160ms ease-out' }}>
              <line
                x1="130"
                y1="130"
                x2="130"
                y2="38"
                stroke={isAligned ? '#10B981' : '#D4AF37'}
                strokeWidth="5"
                strokeLinecap="round"
              />
              <polygon
                points="130,22 120,44 140,44"
                fill={isAligned ? '#10B981' : '#D4AF37'}
              />
              {/* Kaaba marker */}
              <rect x="122" y="46" width="16" height="16" rx="3" fill="#051B16" stroke="#F5D061" strokeWidth="2" />
            </g>

            <circle cx="130" cy="130" r="7" fill="#064E3B" stroke="#D4AF37" strokeWidth="2.5" />
          </svg>
        </div>

        <div className="text-center mt-6 space-y-1">
          <p className="font-mono-tabular text-3xl font-semibold text-[#064E3B] dark:text-[#F5D061]">
            {Math.round(bearing)}°
          </p>
          <p className="text-xs text-[#526961] dark:text-[#A7F3D0]">
            {sensorActive
              ? isBn
                ? 'ডিভাইস কম্পাস সক্রিয় — কাবা চিহ্নের দিকে ঘুরুন'
                : 'Live device heading active — align the Kaaba pointer upward'
              : isBn
              ? `উত্তর দিক থেকে ঘড়ির কাঁটার দিকে ${Math.round(bearing)}° কোণে মুখ করুন`
              : `Desktop / fallback mode: Face ${Math.round(bearing)}° clockwise from true North`}
          </p>
        </div>
      </section>

      <section className="lg:col-span-5 rounded-3xl bg-white dark:bg-[#0B2922] border border-[#E2DDD2] dark:border-[#1E4D40] p-6 sm:p-8 flex flex-col justify-between space-y-6">
        <div className="space-y-5">
          <div className="flex items-center gap-2 text-[#064E3B] dark:text-[#F5D061]">
            <Compass className="w-5 h-5" />
            <h2 className="font-display text-xl font-semibold">{strings.navQibla}</h2>
          </div>

          <div className="divide-y divide-[#EFECE4] dark:divide-[#163C32]">
            <div className="py-3 flex justify-between text-sm">
              <span className="text-[#526961] dark:text-[#A7F3D0]">{strings.qiblaBearing}</span>
              <span className="font-mono-tabular font-semibold">{bearing.toFixed(1)}°</span>
            </div>
            <div className="py-3 flex justify-between text-sm">
              <span className="text-[#526961] dark:text-[#A7F3D0]">{strings.distanceToKaaba}</span>
              <span className="font-mono-tabular font-semibold">{Math.round(distanceKm).toLocaleString()} km</span>
            </div>
            <div className="py-3 flex justify-between text-sm">
              <span className="text-[#526961] dark:text-[#A7F3D0]">
                {isBn ? 'কাবা স্থানাঙ্ক' : 'Kaaba Coordinates'}
              </span>
              <span className="font-mono-tabular">21.4225° N, 39.8262° E</span>
            </div>
          </div>

          <div className="rounded-2xl bg-[#F7F6F2] dark:bg-[#07211B] p-4 space-y-2">
            <h3 className="text-sm font-semibold text-[#0D1F1A] dark:text-[#ECFDF5]">
              {strings.calibrationTitle}
            </h3>
            <p className="text-xs leading-relaxed text-[#526961] dark:text-[#A7F3D0]">
              {strings.calibrationBody}
            </p>
          </div>
        </div>

        <button
          type="button"
          onClick={onOpenLocationSettings}
          className="min-h-[44px] w-full rounded-xl border border-[#064E3B] dark:border-[#F5D061] text-[#064E3B] dark:text-[#F5D061] text-sm font-semibold hover:bg-[#064E3B]/5 dark:hover:bg-[#F5D061]/10 transition-colors cursor-pointer"
        >
          {isBn ? 'শহর বা অবস্থান পরিবর্তন করুন' : 'Change City or GPS Location'}
        </button>
      </section>
    </div>
  );
};
